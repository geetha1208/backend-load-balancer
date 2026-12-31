package com.example.loadbalancer.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PostgresDatabaseUrlTest {
    @Test
    void convertsRenderUrlAndExtractsEmbeddedCredentials() {
        var connection = PostgresDatabaseUrl.normalize(
                "postgresql://db-user:p%40ssword@db.example:5432/app?sslmode=require",
                null,
                null
        );

        assertEquals("jdbc:postgresql://db.example:5432/app?sslmode=require", connection.url());
        assertEquals("db-user", connection.username());
        assertEquals("p@ssword", connection.password());
    }

    @Test
    void explicitCredentialsOverrideCredentialsInRenderUrl() {
        var connection = PostgresDatabaseUrl.normalize(
                "postgres://url-user:url-password@db.example/app",
                "configured-user",
                "configured-password"
        );

        assertEquals("jdbc:postgresql://db.example/app", connection.url());
        assertEquals("configured-user", connection.username());
        assertEquals("configured-password", connection.password());
    }

    @Test
    void leavesJdbcUrlsUnchanged() {
        var connection = PostgresDatabaseUrl.normalize(
                "jdbc:postgresql://localhost:5432/browser_stack",
                null,
                null
        );

        assertEquals("jdbc:postgresql://localhost:5432/browser_stack", connection.url());
        assertEquals("postgres", connection.username());
        assertEquals("", connection.password());
    }

    @Test
    void configuresDataSourceFromRenderUrl() {
        DataSourceProperties properties = new DataSourceProperties();
        properties.setUrl("postgresql://db-user:db-password@db.example:5432/app");

        var dataSource = new DatabaseConfiguration().dataSource(properties);
        try {
            assertEquals("jdbc:postgresql://db.example:5432/app", dataSource.getJdbcUrl());
            assertEquals("db-user", dataSource.getUsername());
            assertEquals("db-password", dataSource.getPassword());
        } finally {
            dataSource.close();
        }
    }
}
