package com.example.loadbalancer.config;

import java.net.URI;

final class PostgresDatabaseUrl {
    private PostgresDatabaseUrl() {
    }

    static ConnectionDetails normalize(String url, String username, String password) {
        if (url == null) {
            return new ConnectionDetails(null, username, password);
        }

        if (!url.regionMatches(true, 0, "postgres://", 0, "postgres://".length())
                && !url.regionMatches(true, 0, "postgresql://", 0, "postgresql://".length())) {
            return new ConnectionDetails(
                    url,
                    defaultIfEmpty(username, "postgres"),
                    defaultIfEmpty(password, "")
            );
        }

        URI uri;
        try {
            uri = URI.create(url);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Invalid PostgreSQL connection URL");
        }

        if (uri.getHost() == null || uri.getRawAuthority() == null) {
            throw new IllegalArgumentException("PostgreSQL connection URL must include a host");
        }

        boolean hasUsername = username != null && !username.isEmpty();
        boolean hasPassword = password != null && !password.isEmpty();
        String normalizedUsername = defaultIfEmpty(username, "postgres");
        String normalizedPassword = defaultIfEmpty(password, "");
        String userInfo = uri.getUserInfo();
        if (userInfo != null) {
            int separator = userInfo.indexOf(':');
            String uriUsername = separator < 0 ? userInfo : userInfo.substring(0, separator);
            String uriPassword = separator < 0 ? null : userInfo.substring(separator + 1);
            if (!hasUsername) {
                normalizedUsername = uriUsername;
            }
            if (!hasPassword) {
                normalizedPassword = uriPassword;
            }
        }

        String authority = uri.getRawAuthority();
        int userInfoEnd = authority.lastIndexOf('@');
        if (userInfoEnd >= 0) {
            authority = authority.substring(userInfoEnd + 1);
        }

        StringBuilder jdbcUrl = new StringBuilder("jdbc:postgresql://")
                .append(authority);
        if (uri.getRawPath() != null) {
            jdbcUrl.append(uri.getRawPath());
        }
        if (uri.getRawQuery() != null) {
            jdbcUrl.append('?').append(uri.getRawQuery());
        }

        return new ConnectionDetails(jdbcUrl.toString(), normalizedUsername, normalizedPassword);
    }

    private static String defaultIfEmpty(String value, String defaultValue) {
        return value == null || value.isEmpty() ? defaultValue : value;
    }

    record ConnectionDetails(String url, String username, String password) {
    }
}
