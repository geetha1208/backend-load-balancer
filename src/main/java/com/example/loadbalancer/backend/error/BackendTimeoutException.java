package com.example.loadbalancer.backend.error;

public class BackendTimeoutException extends RuntimeException {
    public BackendTimeoutException() {
        super("The selected backend timed out");
    }
}
