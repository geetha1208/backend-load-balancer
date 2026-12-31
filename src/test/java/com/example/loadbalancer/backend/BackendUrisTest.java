package com.example.loadbalancer.backend;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BackendUrisTest {
    @Test
    void appendsProxyPathAndPreservesQuery() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/proxy/v1/items");
        request.setQueryString("page=2");

        var uri = BackendUris.proxyUri("https://backend.example/api", request);

        assertEquals("https://backend.example/api/v1/items?page=2", uri.toString());
    }
}
