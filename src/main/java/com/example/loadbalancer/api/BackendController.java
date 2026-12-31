package com.example.loadbalancer.api;

import com.example.loadbalancer.api.dto.BackendResponse;
import com.example.loadbalancer.api.dto.CreateBackendRequest;
import com.example.loadbalancer.backend.BackendService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/backends")
public class BackendController {
    private final BackendService backendService;

    public BackendController(BackendService backendService) {
        this.backendService = backendService;
    }

    @GetMapping
    public List<BackendResponse> list() {
        return backendService.list();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BackendResponse register(@Valid @RequestBody CreateBackendRequest request) {
        return backendService.register(request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        backendService.delete(id);
    }
}
