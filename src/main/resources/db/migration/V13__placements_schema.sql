-- V13: Placements module — redesign drives, add drive applications and offers.

DROP TABLE IF EXISTS placement_drives;

ALTER TABLE companies
    ADD COLUMN website     VARCHAR(255) NULL,
    ADD COLUMN description TEXT NULL,
    ADD COLUMN min_cgpa    DECIMAL(3,2) NOT NULL DEFAULT 0.00;

CREATE TABLE placement_drives (
    id                  BIGINT PRIMARY KEY AUTO_INCREMENT,
    company_id          BIGINT NOT NULL,
    title               VARCHAR(140) NOT NULL,
    role_offered        VARCHAR(120) NOT NULL,
    description         TEXT NULL,
    ctc_lpa             DECIMAL(8,2) NULL COMMENT 'Annual CTC in LPA',
    min_cgpa_required   DECIMAL(3,2) NOT NULL DEFAULT 0.00,
    eligible_programs   VARCHAR(255) NULL COMMENT 'Comma-separated program codes, NULL = all',
    drive_date          DATE NULL,
    application_deadline DATE NULL,
    status              VARCHAR(20) NOT NULL DEFAULT 'UPCOMING' COMMENT 'UPCOMING | OPEN | CLOSED | CANCELLED',
    created_by          BIGINT NOT NULL,
    created_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_pd_company  FOREIGN KEY (company_id)  REFERENCES companies(id),
    CONSTRAINT fk_pd_creator  FOREIGN KEY (created_by)  REFERENCES users(id),
    INDEX idx_pd_status (status)
);

CREATE TABLE drive_applications (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    drive_id        BIGINT NOT NULL,
    student_user_id BIGINT NOT NULL,
    applied_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    shortlisted     BOOLEAN NOT NULL DEFAULT FALSE,
    status          VARCHAR(20) NOT NULL DEFAULT 'APPLIED' COMMENT 'APPLIED | SHORTLISTED | REJECTED | OFFERED | ACCEPTED | DECLINED',
    CONSTRAINT fk_da_drive   FOREIGN KEY (drive_id)        REFERENCES placement_drives(id),
    CONSTRAINT fk_da_student FOREIGN KEY (student_user_id) REFERENCES users(id),
    UNIQUE KEY uq_drive_app (drive_id, student_user_id),
    INDEX idx_da_student (student_user_id)
);

CREATE TABLE placement_offers (
    id                  BIGINT PRIMARY KEY AUTO_INCREMENT,
    drive_application_id BIGINT NOT NULL UNIQUE,
    ctc_lpa             DECIMAL(8,2) NOT NULL,
    role                VARCHAR(120) NOT NULL,
    offer_date          DATE NOT NULL,
    joining_date        DATE NULL,
    accepted            BOOLEAN NULL COMMENT 'NULL=pending, TRUE=accepted, FALSE=declined',
    offer_letter_file_id BIGINT NULL,
    CONSTRAINT fk_po_drive_app FOREIGN KEY (drive_application_id) REFERENCES drive_applications(id),
    CONSTRAINT fk_po_file      FOREIGN KEY (offer_letter_file_id) REFERENCES stored_files(id) ON DELETE SET NULL
);
