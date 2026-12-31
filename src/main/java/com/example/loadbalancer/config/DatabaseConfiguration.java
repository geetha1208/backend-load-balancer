package com.example.loadbalancer.config;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class DatabaseConfiguration {
    @Bean
    @ConfigurationProperties("spring.datasource.hikari")
    public HikariDataSource dataSource(DataSourceProperties properties) {
        PostgresDatabaseUrl.ConnectionDetails connection = PostgresDatabaseUrl.normalize(
                properties.getUrl(),
                properties.getUsername(),
                properties.getPassword()
        );
        properties.setUrl(connection.url());
        properties.setUsername(connection.username());
        properties.setPassword(connection.password());

        return properties.initializeDataSourceBuilder()
                .type(HikariDataSource.class)
                .build();
    }
}
