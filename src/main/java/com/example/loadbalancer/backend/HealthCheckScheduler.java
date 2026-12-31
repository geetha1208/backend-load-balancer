package com.example.loadbalancer.backend;

import com.example.loadbalancer.backend.http.BackendHttpClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpResponse;
import java.util.List;

@Component
public class HealthCheckScheduler {
    private static final Logger logger = LoggerFactory.getLogger(HealthCheckScheduler.class);

    private final BackendServerRepository repository;
    private final BackendService backendService;
    private final BackendHttpClient httpClient;

    public HealthCheckScheduler(
            BackendServerRepository repository,
            BackendService backendService,
            BackendHttpClient httpClient
    ) {
        this.repository = repository;
        this.backendService = backendService;
        this.httpClient = httpClient;
    }

    @Scheduled(fixedDelay = 15000, initialDelay = 0)
    public void checkBackends() {
        List<BackendServer> backends = repository.findAllByActiveTrueOrderByCreatedAtAsc();
        for (BackendServer backend : backends) {
            check(backend);
        }
    }

    private void check(BackendServer backend) {
        try {
            URI healthUri = BackendUris.healthUri(backend.getUrl());
            HttpResponse<Void> response = httpClient.get(healthUri);
            int status = response.statusCode();
            boolean healthy = status >= 200 && status < 300;
            backendService.recordHealth(
                    backend.getId(),
                    healthy,
                    healthy ? null : "Health check returned HTTP " + status
            );
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            backendService.recordHealth(backend.getId(), false, "Health check interrupted");
            logger.warn("Health check was interrupted for backend {}", backend.getId());
            return;
        } catch (IOException | IllegalArgumentException exception) {
            backendService.recordHealth(backend.getId(), false, exception.getMessage());
            logger.debug("Health check failed for backend {}: {}", backend.getId(), exception.getMessage());
        }
    }
}
