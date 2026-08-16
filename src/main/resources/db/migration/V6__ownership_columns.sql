-- V6: Link applicants to user accounts for ownership enforcement (BOLA fix).
-- Nullable so that applicants created before this migration are not orphaned.
ALTER TABLE applicants
    ADD COLUMN user_id BIGINT NULL,
    ADD CONSTRAINT fk_applicants_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL,
    ADD INDEX idx_applicants_user_id (user_id);
