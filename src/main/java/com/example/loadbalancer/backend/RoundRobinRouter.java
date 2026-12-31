package com.example.loadbalancer.backend;

import com.example.loadbalancer.backend.error.NoHealthyBackendException;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class RoundRobinRouter {
    private final BackendServerRepository repository;
    private final AtomicLong nextIndex = new AtomicLong();

    public RoundRobinRouter(BackendServerRepository repository) {
        this.repository = repository;
    }

    public BackendServer nextBackend() {
        List<BackendServer> healthy = repository.findAllByActiveTrueAndHealthyTrueOrderByCreatedAtAsc();
        if (healthy.isEmpty()) {
            throw new NoHealthyBackendException();
        }
        int index = (int) Math.floorMod(nextIndex.getAndIncrement(), healthy.size());
        return healthy.get(index);
    }
}
