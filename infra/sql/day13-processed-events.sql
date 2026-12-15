CREATE TABLE IF NOT EXISTS productdb.processed_events (
    event_id     CHAR(36)  NOT NULL PRIMARY KEY,
    processed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
