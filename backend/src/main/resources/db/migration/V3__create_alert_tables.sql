CREATE TABLE alerts (
                        id               UUID PRIMARY KEY,
                        rule_id          VARCHAR(60)  NOT NULL,
                        title            VARCHAR(200) NOT NULL,
                        message          TEXT         NOT NULL,
                        source           VARCHAR(100) NOT NULL,
                        actor_ip         VARCHAR(45)  NOT NULL,
                        actor_account_id VARCHAR(100),
                        origin_country   VARCHAR(100),
                        origin_city      VARCHAR(100),
                        severity         VARCHAR(10)  NOT NULL
                            CHECK (severity IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')),
                        status           VARCHAR(20)  NOT NULL
                            CHECK (status IN ('OPEN', 'INVESTIGATING', 'RESOLVED')),
                        first_seen       TIMESTAMPTZ  NOT NULL,
                        last_seen        TIMESTAMPTZ  NOT NULL,
                        version          BIGINT       NOT NULL DEFAULT 0,
                        CHECK (first_seen <= last_seen)
);

CREATE TABLE alert_evidence (
                                alert_id UUID NOT NULL REFERENCES alerts (id) ON DELETE CASCADE,
                                event_id UUID NOT NULL REFERENCES events (id),
                                PRIMARY KEY (alert_id, event_id)
);

CREATE TABLE alert_hypotheses (
                                  id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                                  alert_id     UUID        NOT NULL REFERENCES alerts (id) ON DELETE CASCADE,
                                  description  TEXT        NOT NULL,
                                  confidence   VARCHAR(10) NOT NULL CHECK (confidence IN ('LOW', 'MEDIUM', 'HIGH')),
                                  supported_by JSONB       NOT NULL
);

CREATE TABLE alert_actions (
                               id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                               alert_id     UUID         NOT NULL REFERENCES alerts (id) ON DELETE CASCADE,
                               type         VARCHAR(30)  NOT NULL,
                               performed_at TIMESTAMPTZ  NOT NULL,
                               performed_by VARCHAR(100) NOT NULL,
                               detail       TEXT
);

-- used to find an unresolved alert to correlate with
CREATE INDEX idx_alerts_correlation
    ON alerts (rule_id, source, actor_ip, actor_account_id)
    WHERE status <> 'RESOLVED';