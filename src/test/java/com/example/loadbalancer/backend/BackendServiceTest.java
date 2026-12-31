package com.example.loadbalancer.backend;

import com.example.loadbalancer.api.dto.CreateBackendRequest;
import com.example.loadbalancer.backend.error.InvalidBackendUrlException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class BackendServiceTest {
    @Mock
    private BackendServerRepository repository;

    @InjectMocks
    private BackendService backendService;

    @Test
    void rejectsNonHttpBackendUrlsWithoutSaving() {
        assertThrows(
                InvalidBackendUrlException.class,
                () -> backendService.register(new CreateBackendRequest("file:///etc/passwd"))
        );

        verify(repository, never()).save(org.mockito.ArgumentMatchers.any(BackendServer.class));
    }
}
