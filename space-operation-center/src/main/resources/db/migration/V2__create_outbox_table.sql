CREATE TABLE outbox (
    id          UUID                     NOT NULL DEFAULT gen_random_uuid() PRIMARY KEY,
    aggregate_id BIGINT                  NOT NULL,
    event_type  TEXT                     NOT NULL,
    payload     JSONB                    NOT NULL,
    created_at  TIMESTAMPTZ              NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status      TEXT                     NOT NULL DEFAULT 'PENDING'
);

CREATE INDEX idx_outbox_status ON outbox(status);
CREATE INDEX idx_outbox_created_at ON outbox(created_at);
