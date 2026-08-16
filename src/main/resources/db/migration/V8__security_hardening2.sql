-- V8: Security hardening columns.
ALTER TABLE users
    ADD COLUMN password_change_required BOOLEAN NOT NULL DEFAULT FALSE;

-- Also add ownerId to stored_files to support ownership-based download checks.
ALTER TABLE stored_files
    ADD COLUMN owner_user_id BIGINT NULL,
    ADD CONSTRAINT fk_stored_files_user FOREIGN KEY (owner_user_id) REFERENCES users(id) ON DELETE SET NULL;
