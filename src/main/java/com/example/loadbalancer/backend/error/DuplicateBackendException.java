package com.example.loadbalancer.backend.error;

public class DuplicateBackendException extends RuntimeException {
    public DuplicateBackendException(String url) {
        super("Backend URL is already registered: " + url);
    }
}
