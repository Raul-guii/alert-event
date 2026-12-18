CREATE TABLE events (
    id                UUID PRIMARY KEY,
    schema_version    SMALLINT     NOT NULL,
    event_type        VARCHAR(40)  NOT NULL,
    occurred_at       TIMESTAMPTZ  NOT NULL,
    received_at       TIMESTAMPTZ  NOT NULL,
    source            VARCHAR(100) NOT NULL,
    actor_ip          VARCHAR(45)  NOT NULL,
    actor_account_id  VARCHAR(100),
    request_method    VARCHAR(10),
    request_path      VARCHAR(500),
    attributes        JSONB
);

CREATE INDEX idx_events_ip_occurred      ON events (actor_ip, occurred_at);
CREATE INDEX idx_events_account_occurred ON events (actor_account_id, occurred_at);