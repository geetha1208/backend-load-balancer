# Backend Load Balancer

A minimal Java 21 / Spring Boot backend load balancer with a PostgreSQL-backed server registry and browser dashboard.

## Run locally

Create the PostgreSQL database `browser_stack`, then set connection details in PowerShell:

```powershell
$env:SPRING_DATASOURCE_URL = "jdbc:postgresql://localhost:5432/browser_stack"
$env:SPRING_DATASOURCE_USERNAME = "postgres"
$env:SPRING_DATASOURCE_PASSWORD = "your-local-password"
mvn spring-boot:run
```

Open `http://localhost:10000`. Flyway creates the schema on startup.

## API

- `GET /api/backends` — list configured backends and health/request counts.
- `POST /api/backends` — register a backend with `{"url":"https://backend.example"}`.
- `DELETE /api/backends/{id}` — remove a backend.
- `ANY /proxy/{path}` — forward the request path, method, query, body, and non-hop-by-hop headers.

Backends are checked with `GET {backend-base-url}/health` every 15 seconds. A 2xx response means healthy. A request sent to a backend increments its request count. No automatic retry is performed. No healthy backend returns `503`; an upstream timeout returns `504`; another upstream connection failure returns `502`.

## Render

Deploy this repository as a Docker-based Web Service and create a Render PostgreSQL database in the same region. Configure `SPRING_DATASOURCE_URL` with the database's internal URL or a JDBC URL. PostgreSQL URLs beginning with `postgres://` or `postgresql://` are converted to JDBC format at startup; credentials embedded in those URLs are used unless `SPRING_DATASOURCE_USERNAME` or `SPRING_DATASOURCE_PASSWORD` is set explicitly. The service listens on Render's `PORT` (default `10000`).

This demo has no authentication. Do not expose sensitive backends or use it as a production public proxy without adding access control and destination restrictions.
