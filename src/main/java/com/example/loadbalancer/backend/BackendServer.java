package com.example.loadbalancer.backend;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "backend_server")
public class BackendServer {
    @Id
    private UUID id;

    @Column(nullable = false, unique = true, length = 2048)
    private String url;

    @Column(nullable = false)
    private boolean active;

    @Column(nullable = false)
    private boolean healthy;

    @Column(name = "requests_handled", nullable = false)
    private long requestsHandled;

    @Column(name = "last_checked_at")
    private Instant lastCheckedAt;

    @Column(name = "last_health_error", length = 500)
    private String lastHealthError;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected BackendServer() {
    }

    public BackendServer(String url) {
        this.id = UUID.randomUUID();
        this.url = url;
        this.active = true;
        this.healthy = false;
        this.requestsHandled = 0;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public String getUrl() {
        return url;
    }

    public boolean isActive() {
        return active;
    }

    public boolean isHealthy() {
        return healthy;
    }

    public long getRequestsHandled() {
        return requestsHandled;
    }

    public Instant getLastCheckedAt() {
        return lastCheckedAt;
    }

    public String getLastHealthError() {
        return lastHealthError;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setHealth(boolean healthy, Instant checkedAt, String error) {
        this.healthy = healthy;
        this.lastCheckedAt = checkedAt;
        this.lastHealthError = error;
    }
}
