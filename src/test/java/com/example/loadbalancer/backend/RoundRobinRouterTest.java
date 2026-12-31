package com.example.loadbalancer.backend;

import com.example.loadbalancer.backend.error.NoHealthyBackendException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RoundRobinRouterTest {
    @Mock
    private BackendServerRepository repository;

    @InjectMocks
    private RoundRobinRouter router;

    @Test
    void rotatesAcrossHealthyBackends() {
        BackendServer first = new BackendServer("https://one.example");
        BackendServer second = new BackendServer("https://two.example");
        when(repository.findAllByActiveTrueAndHealthyTrueOrderByCreatedAtAsc())
                .thenReturn(List.of(first, second));

        assertSame(first, router.nextBackend());
        assertSame(second, router.nextBackend());
        assertSame(first, router.nextBackend());
    }

    @Test
    void failsWhenThereAreNoHealthyBackends() {
        when(repository.findAllByActiveTrueAndHealthyTrueOrderByCreatedAtAsc()).thenReturn(List.of());

        assertThrows(NoHealthyBackendException.class, router::nextBackend);
    }
}
