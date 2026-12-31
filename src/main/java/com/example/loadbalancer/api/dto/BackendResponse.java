package com.example.loadbalancer.api.dto;

import com.example.loadbalancer.backend.BackendServer;

import java.time.Instant;
import java.util.UUID;

public record BackendResponse(
        UUID id,
        String url,
        boolean active,
        boolean healthy,
        long requestsHandled,
        Instant lastCheckedAt,
        String lastHealthError,
        Instant createdAt
) {
    public static BackendResponse from(BackendServer backend) {
        return new BackendResponse(
                backend.getId(),
                backend.getUrl(),
                backend.isActive(),
                backend.isHealthy(),
                backend.getRequestsHandled(),
                backend.getLastCheckedAt(),
                backend.getLastHealthError(),
                backend.getCreatedAt()
        );
    }
}
