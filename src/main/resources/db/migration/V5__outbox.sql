-- Outbox table for reliable domain event publishing.
-- Events are written within the same MySQL transaction as the business operation,
-- then a background scheduler relays them to RabbitMQ.
CREATE TABLE outbox_events (
    id             BIGINT PRIMARY KEY AUTO_INCREMENT,
    event_type     VARCHAR(120) NOT NULL,
    aggregate_type VARCHAR(80)  NOT NULL,
    aggregate_id   VARCHAR(80),
    routing_key    VARCHAR(200) NOT NULL,
    payload_json   TEXT         NOT NULL,
    created_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    published_at   TIMESTAMP    NULL,
    attempts       INT          NOT NULL DEFAULT 0,
    last_error     TEXT         NULL,
    INDEX idx_outbox_unpublished (published_at, created_at)
);
