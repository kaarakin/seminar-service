CREATE TABLE inbox (
    event_id     TEXT        NOT NULL PRIMARY KEY,
    aggregate_id BIGINT      NOT NULL,
    event_type   TEXT        NOT NULL,
    processed_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_inbox_aggregate_id ON inbox(aggregate_id);
