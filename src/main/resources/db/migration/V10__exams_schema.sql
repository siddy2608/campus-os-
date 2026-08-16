-- V10: Examinations module — exam sessions, marks, grading schemes.

DROP TABLE IF EXISTS marks_entries;
DROP TABLE IF EXISTS exams;

CREATE TABLE grade_schemes (
    id   BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(80) NOT NULL UNIQUE
);

CREATE TABLE grade_scheme_rules (
    id           BIGINT PRIMARY KEY AUTO_INCREMENT,
    scheme_id    BIGINT NOT NULL,
    min_percent  DECIMAL(5,2) NOT NULL,
    max_percent  DECIMAL(5,2) NOT NULL,
    grade        VARCHAR(4) NOT NULL,
    grade_points DECIMAL(4,2) NOT NULL,
    CONSTRAINT fk_gsr_scheme FOREIGN KEY (scheme_id) REFERENCES grade_schemes(id)
);

-- Seed default 10-point grading scheme
INSERT INTO grade_schemes (name) VALUES ('10-POINT');
INSERT INTO grade_scheme_rules (scheme_id, min_percent, max_percent, grade, grade_points) VALUES
(1, 90, 100, 'O',  10.0),
(1, 80,  89, 'A+',  9.0),
(1, 70,  79, 'A',   8.0),
(1, 60,  69, 'B+',  7.0),
(1, 50,  59, 'B',   6.0),
(1, 45,  49, 'C',   5.0),
(1, 40,  44, 'P',   4.0),
(1,  0,  39, 'F',   0.0);

CREATE TABLE exam_sessions (
    id                  BIGINT PRIMARY KEY AUTO_INCREMENT,
    academic_course_id  BIGINT NOT NULL,
    batch_id            BIGINT NOT NULL,
    name                VARCHAR(120) NOT NULL,
    exam_type           VARCHAR(40) NOT NULL COMMENT 'MID_TERM | END_TERM | SUPPLEMENTARY | INTERNAL',
    max_marks           DECIMAL(6,2) NOT NULL,
    exam_date           DATE NULL,
    grade_scheme_id     BIGINT NOT NULL DEFAULT 1,
    created_by_user_id  BIGINT NOT NULL,
    created_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_es_course  FOREIGN KEY (academic_course_id) REFERENCES academic_courses(id),
    CONSTRAINT fk_es_batch   FOREIGN KEY (batch_id)           REFERENCES batches(id),
    CONSTRAINT fk_es_scheme  FOREIGN KEY (grade_scheme_id)    REFERENCES grade_schemes(id),
    CONSTRAINT fk_es_creator FOREIGN KEY (created_by_user_id) REFERENCES users(id)
);

CREATE TABLE marks_entries (
    id                  BIGINT PRIMARY KEY AUTO_INCREMENT,
    exam_session_id     BIGINT NOT NULL,
    student_user_id     BIGINT NOT NULL,
    marks_obtained      DECIMAL(6,2) NOT NULL,
    percentage          DECIMAL(5,2) NOT NULL,
    grade               VARCHAR(4) NOT NULL,
    grade_points        DECIMAL(4,2) NOT NULL,
    graded_by_user_id   BIGINT NOT NULL,
    created_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_me_session FOREIGN KEY (exam_session_id)   REFERENCES exam_sessions(id),
    CONSTRAINT fk_me_student FOREIGN KEY (student_user_id)   REFERENCES users(id),
    CONSTRAINT fk_me_grader  FOREIGN KEY (graded_by_user_id) REFERENCES users(id),
    UNIQUE KEY uq_marks (exam_session_id, student_user_id),
    INDEX idx_me_student (student_user_id)
);
