package com.example.loadbalancer.api;

import com.example.loadbalancer.backend.error.BackendNotFoundException;
import com.example.loadbalancer.backend.error.BackendTimeoutException;
import com.example.loadbalancer.backend.error.BadGatewayException;
import com.example.loadbalancer.backend.error.DuplicateBackendException;
import com.example.loadbalancer.backend.error.InvalidBackendUrlException;
import com.example.loadbalancer.backend.error.NoHealthyBackendException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.stream.Collectors;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(
            MethodArgumentNotValidException exception,
            HttpServletRequest request
    ) {
        String message = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return error(HttpStatus.BAD_REQUEST, message, request);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, InvalidBackendUrlException.class})
    public ResponseEntity<ApiError> handleBadRequest(Exception exception, HttpServletRequest request) {
        String message = exception instanceof InvalidBackendUrlException
                ? exception.getMessage()
                : "Request body is invalid";
        return error(HttpStatus.BAD_REQUEST, message, request);
    }

    @ExceptionHandler(DuplicateBackendException.class)
    public ResponseEntity<ApiError> handleDuplicate(
            DuplicateBackendException exception,
            HttpServletRequest request
    ) {
        return error(HttpStatus.CONFLICT, exception.getMessage(), request);
    }

    @ExceptionHandler(BackendNotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(
            BackendNotFoundException exception,
            HttpServletRequest request
    ) {
        return error(HttpStatus.NOT_FOUND, exception.getMessage(), request);
    }

    @ExceptionHandler(NoHealthyBackendException.class)
    public ResponseEntity<ApiError> handleUnavailable(
            NoHealthyBackendException exception,
            HttpServletRequest request
    ) {
        return error(HttpStatus.SERVICE_UNAVAILABLE, exception.getMessage(), request);
    }

    @ExceptionHandler(BackendTimeoutException.class)
    public ResponseEntity<ApiError> handleTimeout(
            BackendTimeoutException exception,
            HttpServletRequest request
    ) {
        return error(HttpStatus.GATEWAY_TIMEOUT, exception.getMessage(), request);
    }

    @ExceptionHandler(BadGatewayException.class)
    public ResponseEntity<ApiError> handleBadGateway(
            BadGatewayException exception,
            HttpServletRequest request
    ) {
        return error(HttpStatus.BAD_GATEWAY, exception.getMessage(), request);
    }

    private ResponseEntity<ApiError> error(HttpStatus status, String message, HttpServletRequest request) {
        return ResponseEntity.status(status)
                .body(new ApiError(Instant.now(), status.value(), status.getReasonPhrase(), message, request.getRequestURI()));
    }

    public record ApiError(Instant timestamp, int status, String error, String message, String path) {
    }
}
