-- V9: Academics module — courses, batches, student enrollments.

-- Redesign academic_programs as academic_courses (drop old table if empty, recreate)
DROP TABLE IF EXISTS courses;
DROP TABLE IF EXISTS academic_programs;

CREATE TABLE academic_courses (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    code            VARCHAR(40) NOT NULL UNIQUE,
    title           VARCHAR(160) NOT NULL,
    credits         INT NOT NULL DEFAULT 3,
    department_id   BIGINT NOT NULL,
    faculty_user_id BIGINT NULL COMMENT 'Primary assigned faculty member',
    active          BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_ac_department FOREIGN KEY (department_id) REFERENCES departments(id),
    CONSTRAINT fk_ac_faculty    FOREIGN KEY (faculty_user_id) REFERENCES users(id) ON DELETE SET NULL
);

CREATE TABLE batches (
    id                 BIGINT PRIMARY KEY AUTO_INCREMENT,
    academic_course_id BIGINT NOT NULL,
    name               VARCHAR(80) NOT NULL,
    academic_year      VARCHAR(20) NOT NULL COMMENT 'e.g. 2025-26',
    semester           INT NOT NULL,
    capacity           INT NOT NULL DEFAULT 60,
    created_at         TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_batches_course FOREIGN KEY (academic_course_id) REFERENCES academic_courses(id),
    UNIQUE KEY uq_batch (academic_course_id, name, academic_year, semester)
);

CREATE TABLE student_enrollments (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    batch_id        BIGINT NOT NULL,
    student_user_id BIGINT NOT NULL,
    enrolled_at     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status          VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' COMMENT 'ACTIVE | DROPPED | COMPLETED',
    CONSTRAINT fk_se_batch   FOREIGN KEY (batch_id)        REFERENCES batches(id),
    CONSTRAINT fk_se_student FOREIGN KEY (student_user_id) REFERENCES users(id),
    UNIQUE KEY uq_enrollment (batch_id, student_user_id)
);
