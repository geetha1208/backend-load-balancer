CREATE TABLE backend_server (
    id UUID PRIMARY KEY,
    url VARCHAR(2048) NOT NULL UNIQUE,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    healthy BOOLEAN NOT NULL DEFAULT FALSE,
    requests_handled BIGINT NOT NULL DEFAULT 0,
    last_checked_at TIMESTAMPTZ,
    last_health_error VARCHAR(500),
    created_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_backend_server_active_healthy_created
    ON backend_server (active, healthy, created_at);
