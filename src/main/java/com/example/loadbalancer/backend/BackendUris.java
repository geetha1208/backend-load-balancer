package com.example.loadbalancer.backend;

import jakarta.servlet.http.HttpServletRequest;

import java.net.URI;

public final class BackendUris {
    private BackendUris() {
    }

    public static URI healthUri(String baseUrl) {
        return URI.create(baseUrl + "/health");
    }

    public static URI proxyUri(String baseUrl, HttpServletRequest request) {
        URI base = URI.create(baseUrl);
        String contextPath = request.getContextPath();
        String requestPath = request.getRequestURI().substring(contextPath.length());
        String proxyPath = requestPath.substring("/proxy".length());
        String path = base.getRawPath() == null ? "" : base.getRawPath();
        String query = request.getQueryString() == null ? "" : "?" + request.getQueryString();
        return URI.create(base.getScheme() + "://" + base.getRawAuthority() + path + proxyPath + query);
    }
}
