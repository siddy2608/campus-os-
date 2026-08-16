CREATE TABLE roles (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(200),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(160) NOT NULL UNIQUE,
    password_hash VARCHAR(120) NOT NULL,
    full_name VARCHAR(120) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    assigned_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_user_roles_role FOREIGN KEY (role_id) REFERENCES roles(id)
);

CREATE TABLE departments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    code VARCHAR(40) NOT NULL UNIQUE,
    name VARCHAR(140) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE programs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    code VARCHAR(40) NOT NULL UNIQUE,
    name VARCHAR(160) NOT NULL,
    level VARCHAR(40) NOT NULL,
    duration_semesters INT NOT NULL,
    department_id BIGINT NOT NULL,
    CONSTRAINT fk_programs_department FOREIGN KEY (department_id) REFERENCES departments(id)
);

CREATE TABLE applicants (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    first_name VARCHAR(80) NOT NULL,
    last_name VARCHAR(80) NOT NULL,
    email VARCHAR(160) NOT NULL,
    phone VARCHAR(30),
    date_of_birth DATE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_applicants_email (email)
);

CREATE TABLE applications (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    application_number VARCHAR(40) NOT NULL UNIQUE,
    applicant_id BIGINT NOT NULL,
    program_id BIGINT NOT NULL,
    status VARCHAR(40) NOT NULL,
    merit_score DECIMAL(8, 2) NOT NULL,
    submitted_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_applications_applicant FOREIGN KEY (applicant_id) REFERENCES applicants(id),
    CONSTRAINT fk_applications_program FOREIGN KEY (program_id) REFERENCES programs(id),
    INDEX idx_applications_status (status),
    INDEX idx_applications_submitted_at (submitted_at)
);

CREATE TABLE entrance_scores (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    application_id BIGINT NOT NULL UNIQUE,
    exam_name VARCHAR(80) NOT NULL,
    score DECIMAL(8, 2) NOT NULL,
    exam_rank INT,
    CONSTRAINT fk_entrance_scores_application FOREIGN KEY (application_id) REFERENCES applications(id)
);

CREATE TABLE seat_allocations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    application_id BIGINT NOT NULL UNIQUE,
    round_number INT NOT NULL,
    category VARCHAR(60) NOT NULL,
    allocated BOOLEAN NOT NULL DEFAULT FALSE,
    allocated_at TIMESTAMP NULL,
    CONSTRAINT fk_seat_allocations_application FOREIGN KEY (application_id) REFERENCES applications(id)
);

CREATE TABLE academic_programs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    code VARCHAR(40) NOT NULL UNIQUE,
    name VARCHAR(160) NOT NULL,
    degree_level VARCHAR(40) NOT NULL
);

CREATE TABLE courses (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    code VARCHAR(40) NOT NULL UNIQUE,
    title VARCHAR(160) NOT NULL,
    credits INT NOT NULL,
    academic_program_id BIGINT,
    CONSTRAINT fk_courses_academic_program FOREIGN KEY (academic_program_id) REFERENCES academic_programs(id)
);

CREATE TABLE exams (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(120) NOT NULL,
    term VARCHAR(40) NOT NULL,
    starts_on DATE
);

CREATE TABLE marks_entries (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    exam_id BIGINT,
    student_user_id BIGINT NOT NULL,
    course_code VARCHAR(40) NOT NULL,
    marks DECIMAL(6, 2) NOT NULL,
    CONSTRAINT fk_marks_entries_exam FOREIGN KEY (exam_id) REFERENCES exams(id)
);

CREATE TABLE fee_structures (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    program_code VARCHAR(40) NOT NULL,
    term VARCHAR(40) NOT NULL,
    amount DECIMAL(12, 2) NOT NULL
);

CREATE TABLE invoices (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_user_id BIGINT NOT NULL,
    total_amount DECIMAL(12, 2) NOT NULL,
    status VARCHAR(40) NOT NULL,
    due_date DATE
);

CREATE TABLE companies (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(160) NOT NULL UNIQUE,
    industry VARCHAR(120)
);

CREATE TABLE placement_drives (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    company_id BIGINT,
    title VARCHAR(140) NOT NULL,
    drive_date DATE,
    CONSTRAINT fk_placement_drives_company FOREIGN KEY (company_id) REFERENCES companies(id)
);

CREATE TABLE hostels (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(120) NOT NULL UNIQUE,
    hostel_type VARCHAR(40) NOT NULL
);

CREATE TABLE rooms (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    hostel_id BIGINT,
    room_number VARCHAR(40) NOT NULL,
    capacity INT NOT NULL,
    CONSTRAINT fk_rooms_hostel FOREIGN KEY (hostel_id) REFERENCES hostels(id)
);

CREATE TABLE audit_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    actor VARCHAR(80) NOT NULL,
    action VARCHAR(120) NOT NULL,
    aggregate_type VARCHAR(80) NOT NULL,
    aggregate_id VARCHAR(80),
    occurred_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
