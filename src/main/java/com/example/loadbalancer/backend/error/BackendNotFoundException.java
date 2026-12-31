package com.example.loadbalancer.backend.error;

import java.util.UUID;

public class BackendNotFoundException extends RuntimeException {
    public BackendNotFoundException(UUID id) {
        super("Backend server not found: " + id);
    }
}
