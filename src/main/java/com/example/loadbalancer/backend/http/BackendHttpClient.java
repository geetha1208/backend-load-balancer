package com.example.loadbalancer.backend.http;

import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

@Component
public class BackendHttpClient {
    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3))
            .followRedirects(HttpClient.Redirect.NEVER)
            .build();

    public HttpResponse<Void> get(URI uri) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(uri)
                .timeout(Duration.ofSeconds(3))
                .GET()
                .build();
        return client.send(request, HttpResponse.BodyHandlers.discarding());
    }

    public HttpResponse<byte[]> forward(URI uri, String method, byte[] body, HttpRequest.Builder requestBuilder)
            throws IOException, InterruptedException {
        HttpRequest.BodyPublisher publisher = body.length == 0
                ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofByteArray(body);
        HttpRequest request = requestBuilder
                .uri(uri)
                .timeout(Duration.ofSeconds(10))
                .method(method, publisher)
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofByteArray());
    }
}
