package com.example.loadbalancer.backend.error;

public class NoHealthyBackendException extends RuntimeException {
    public NoHealthyBackendException() {
        super("No healthy backend server is available");
    }
}
