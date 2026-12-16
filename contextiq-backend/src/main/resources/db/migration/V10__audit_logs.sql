CREATE TABLE audit_logs (
    id          BIGSERIAL PRIMARY KEY,
    actor_email VARCHAR(255),
    action      VARCHAR(50) NOT NULL,
    target_type VARCHAR(30),
    target_id   VARCHAR(50),
    details     VARCHAR(500),
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_audit_logs_created_at ON audit_logs (created_at DESC);