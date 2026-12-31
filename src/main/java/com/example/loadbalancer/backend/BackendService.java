package com.example.loadbalancer.backend;

import com.example.loadbalancer.api.dto.CreateBackendRequest;
import com.example.loadbalancer.api.dto.BackendResponse;
import com.example.loadbalancer.backend.error.BackendNotFoundException;
import com.example.loadbalancer.backend.error.DuplicateBackendException;
import com.example.loadbalancer.backend.error.InvalidBackendUrlException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class BackendService {
    private final BackendServerRepository repository;

    public BackendService(BackendServerRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<BackendResponse> list() {
        return repository.findAllByOrderByCreatedAtAsc().stream().map(BackendResponse::from).toList();
    }

    @Transactional
    public BackendResponse register(CreateBackendRequest request) {
        String url = normalizeAndValidateUrl(request.url());
        if (repository.existsByUrl(url)) {
            throw new DuplicateBackendException(url);
        }
        return BackendResponse.from(repository.save(new BackendServer(url)));
    }

    @Transactional
    public void delete(UUID id) {
        if (!repository.existsById(id)) {
            throw new BackendNotFoundException(id);
        }
        repository.deleteById(id);
    }

    @Transactional
    public void recordHealth(UUID id, boolean healthy, String error) {
        repository.findById(id).ifPresent(server ->
                server.setHealth(healthy, Instant.now(), truncate(error)));
    }

    @Transactional
    public void recordForwardAttempt(UUID id) {
        repository.incrementRequestsHandled(id);
    }

    private String normalizeAndValidateUrl(String value) {
        URI uri;
        try {
            uri = URI.create(value.trim());
        } catch (IllegalArgumentException exception) {
            throw new InvalidBackendUrlException();
        }

        String scheme = uri.getScheme();
        if (!uri.isAbsolute()
                || scheme == null
                || !(scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https"))
                || uri.getHost() == null
                || uri.getRawUserInfo() != null
                || uri.getRawQuery() != null
                || uri.getRawFragment() != null) {
            throw new InvalidBackendUrlException();
        }

        String normalized = uri.toASCIIString();
        while (normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        return normalized;
    }

    private String truncate(String value) {
        if (value == null || value.length() <= 500) {
            return value;
        }
        return value.substring(0, 500);
    }
}
