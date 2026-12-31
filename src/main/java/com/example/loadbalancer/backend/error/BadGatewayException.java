package com.example.loadbalancer.backend.error;

public class BadGatewayException extends RuntimeException {
    public BadGatewayException() {
        super("The selected backend could not be reached");
    }
}
