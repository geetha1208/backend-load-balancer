package com.example.loadbalancer.backend;

import com.example.loadbalancer.backend.error.BackendTimeoutException;
import com.example.loadbalancer.backend.error.BadGatewayException;
import com.example.loadbalancer.backend.error.NoHealthyBackendException;
import com.example.loadbalancer.backend.http.BackendHttpClient;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpResponse;
import java.util.Enumeration;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class ProxyService {
    private static final Set<String> HOP_BY_HOP_HEADERS = Set.of(
            "connection", "keep-alive", "proxy-authenticate", "proxy-authorization",
            "te", "trailer", "transfer-encoding", "upgrade", "host", "content-length"
    );

    private final RoundRobinRouter router;
    private final BackendService backendService;
    private final BackendHttpClient httpClient;

    public ProxyService(
            RoundRobinRouter router,
            BackendService backendService,
            BackendHttpClient httpClient
    ) {
        this.router = router;
        this.backendService = backendService;
        this.httpClient = httpClient;
    }

    public ResponseEntity<byte[]> forward(HttpServletRequest request, byte[] body) {
        BackendServer backend = router.nextBackend();
        URI targetUri = BackendUris.proxyUri(backend.getUrl(), request);
        backendService.recordForwardAttempt(backend.getId());

        try {
            HttpResponse<byte[]> response = httpClient.forward(
                    targetUri,
                    request.getMethod(),
                    body,
                    createRequestBuilder(request)
            );
            return ResponseEntity.status(response.statusCode())
                    .headers(copyResponseHeaders(response))
                    .body(response.body());
        } catch (java.net.http.HttpTimeoutException exception) {
            backendService.recordHealth(backend.getId(), false, "Request timed out");
            throw new BackendTimeoutException();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            backendService.recordHealth(backend.getId(), false, "Request interrupted");
            throw new BadGatewayException();
        } catch (IOException | IllegalArgumentException exception) {
            backendService.recordHealth(backend.getId(), false, exception.getMessage());
            throw new BadGatewayException();
        }
    }

    private java.net.http.HttpRequest.Builder createRequestBuilder(HttpServletRequest request) {
        java.net.http.HttpRequest.Builder builder = java.net.http.HttpRequest.newBuilder();
        Enumeration<String> names = request.getHeaderNames();
        while (names.hasMoreElements()) {
            String name = names.nextElement();
            if (HOP_BY_HOP_HEADERS.contains(name.toLowerCase(Locale.ROOT))) {
                continue;
            }
            List<String> values = java.util.Collections.list(request.getHeaders(name));
            for (String value : values) {
                builder.header(name, value);
            }
        }
        return builder;
    }

    private HttpHeaders copyResponseHeaders(HttpResponse<?> response) {
        HttpHeaders headers = new HttpHeaders();
        response.headers().map().forEach((name, values) -> {
            if (!HOP_BY_HOP_HEADERS.contains(name.toLowerCase(Locale.ROOT))) {
                headers.put(name, values);
            }
        });
        return headers;
    }
}
