CREATE TABLE event_queue (
                             event_id      UUID PRIMARY KEY REFERENCES events (id) ON DELETE CASCADE,
                             status        VARCHAR(20) NOT NULL DEFAULT 'PENDING'
                                 CHECK (status IN ('PENDING', 'PROCESSING', 'DONE', 'FAILED')),
                             attempts      INTEGER     NOT NULL DEFAULT 0,
                             available_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
                             locked_until  TIMESTAMPTZ,
                             processed_at  TIMESTAMPTZ,
                             error_message TEXT
);

-- speeds up the worker's search for pending events
CREATE INDEX idx_event_queue_pending
    ON event_queue (available_at)
    WHERE status = 'PENDING';