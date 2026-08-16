-- V12: Hostel module — allocations and complaints.

ALTER TABLE rooms
    ADD COLUMN current_occupancy INT NOT NULL DEFAULT 0,
    ADD COLUMN status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE' COMMENT 'AVAILABLE | FULL | MAINTENANCE';

CREATE TABLE hostel_allocations (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    room_id         BIGINT NOT NULL,
    student_user_id BIGINT NOT NULL,
    allocated_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    vacated_at      TIMESTAMP NULL,
    status          VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' COMMENT 'ACTIVE | VACATED',
    allocated_by    BIGINT NOT NULL COMMENT 'Admin/Warden user',
    CONSTRAINT fk_ha_room      FOREIGN KEY (room_id)         REFERENCES rooms(id),
    CONSTRAINT fk_ha_student   FOREIGN KEY (student_user_id) REFERENCES users(id),
    CONSTRAINT fk_ha_allocator FOREIGN KEY (allocated_by)    REFERENCES users(id),
    INDEX idx_ha_student (student_user_id),
    INDEX idx_ha_status  (status)
);

CREATE TABLE hostel_complaints (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_user_id BIGINT NOT NULL,
    room_id         BIGINT NULL,
    subject         VARCHAR(200) NOT NULL,
    description     TEXT NOT NULL,
    status          VARCHAR(20) NOT NULL DEFAULT 'OPEN' COMMENT 'OPEN | IN_PROGRESS | RESOLVED | CLOSED',
    resolved_by     BIGINT NULL,
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_hc_student  FOREIGN KEY (student_user_id) REFERENCES users(id),
    CONSTRAINT fk_hc_room     FOREIGN KEY (room_id)         REFERENCES rooms(id),
    CONSTRAINT fk_hc_resolver FOREIGN KEY (resolved_by)     REFERENCES users(id) ON DELETE SET NULL,
    INDEX idx_hc_student (student_user_id),
    INDEX idx_hc_status  (status)
);
