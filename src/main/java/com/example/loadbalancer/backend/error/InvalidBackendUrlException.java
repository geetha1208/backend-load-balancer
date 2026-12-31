package com.example.loadbalancer.backend.error;

public class InvalidBackendUrlException extends RuntimeException {
    public InvalidBackendUrlException() {
        super("url must be an absolute HTTP or HTTPS URL without credentials, query, or fragment");
    }
}
