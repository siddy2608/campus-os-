-- V7: Application status workflow history and additional status values.
CREATE TABLE application_status_history (
    id            BIGINT PRIMARY KEY AUTO_INCREMENT,
    application_id BIGINT NOT NULL,
    from_status   VARCHAR(40) NULL COMMENT 'NULL for the initial SUBMITTED entry',
    to_status     VARCHAR(40) NOT NULL,
    actor_email   VARCHAR(160) NOT NULL,
    comments      TEXT NULL,
    occurred_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_ash_application FOREIGN KEY (application_id) REFERENCES applications(id),
    INDEX idx_ash_application (application_id),
    INDEX idx_ash_occurred_at (occurred_at)
);

-- Seed the initial SUBMITTED history entry for all existing applications
INSERT INTO application_status_history (application_id, from_status, to_status, actor_email, comments, occurred_at)
SELECT id, NULL, 'SUBMITTED', 'system', 'Initial submission', submitted_at
FROM applications;
