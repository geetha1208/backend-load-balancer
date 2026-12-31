package com.example.loadbalancer.backend;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface BackendServerRepository extends JpaRepository<BackendServer, UUID> {
    List<BackendServer> findAllByOrderByCreatedAtAsc();

    List<BackendServer> findAllByActiveTrueOrderByCreatedAtAsc();

    List<BackendServer> findAllByActiveTrueAndHealthyTrueOrderByCreatedAtAsc();

    boolean existsByUrl(String url);

    @Modifying
    @Query("update BackendServer server set server.requestsHandled = server.requestsHandled + 1 where server.id = :id")
    int incrementRequestsHandled(@Param("id") UUID id);
}
