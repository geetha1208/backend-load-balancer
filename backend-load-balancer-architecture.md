# Backend Load Balancer Architecture

## Architecture diagram

```mermaid
flowchart LR
    Client["API client"]
    Browser["Browser dashboard<br/>HTML, CSS, JavaScript"]

    subgraph Render["Render"]
        subgraph App["Spring Boot application · Java 21"]
            UI["Static UI"]
            Admin["Backend management and stats API"]
            Monitor["Scheduled health monitor"]
            Proxy["Proxy controller"]
            Router["Round-robin router<br/>healthy backends only"]
            Forwarder["HTTP request forwarder"]
        end
        DB[("PostgreSQL<br/>backend URLs, health status,<br/>request counts")]
    end

    Backends["Registered backend servers"]

    Browser -->|"Load dashboard"| UI
    Browser <-->|"HTTPS: list/register backends,<br/>read status and counts"| Admin
    Admin <-->|"Read and update backend records"| DB

    Client -->|"HTTP request to proxy route"| Proxy
    Proxy --> Router
    Router -->|"Read active, healthy backends"| DB
    Router -->|"Selected backend"| Forwarder
    Forwarder -->|"Forward request"| Backends
    Backends -->|"Response"| Forwarder
    Forwarder -->|"Update request count"| DB
    Forwarder -->|"Return response or mapped error"| Proxy
    Proxy --> Client

    Monitor -->|"Load registered backends"| DB
    Monitor -->|"Periodic health probes"| Backends
    Backends -->|"Health-check responses"| Monitor
    Monitor -->|"Update health status"| DB
```

## Components and responsibilities

- **Static UI** serves the browser dashboard.
- **Backend management and stats API** registers and lists backend URLs and supplies health and request-count data to the dashboard.
- **Scheduled health monitor** periodically probes registered backends and persists their health status.
- **Proxy controller and request forwarder** receive a client request, forward it to the selected backend, then return its response.
- **Round-robin router** selects among active, healthy backends.
- **PostgreSQL** persists backend URLs, health status, and request counts.

## End-to-end flow

1. An administrator registers backend URLs through the dashboard; the API stores them in PostgreSQL.
2. The health monitor periodically checks registered backends and updates their status in the database.
3. A client sends a request to the Spring Boot proxy.
4. The router gets the active, healthy backends and selects the next backend using round robin.
5. The forwarder sends the request upstream, records the request count, and returns the backend response.
6. If there are no healthy backends, the proxy returns a service-unavailable response. Forwarding failures should be reported as gateway errors.

## Design decisions and assumptions

- Keep the UI, APIs, health checks, and proxy in one Spring Boot application; use PostgreSQL for persisted state.
- For a 75-minute implementation, assume one Render application instance. The round-robin position can remain in memory; multiple instances would require shared coordination.
- The diagram assumes scheduled health checks. The exact health-check path, timing, and definition of a counted request still need agreement.
- Forwarding method, path, headers, and body should be defined before implementation; the architecture leaves that proxy contract open.
