-- V11: Fees module — fee structures, invoices, payments.

DROP TABLE IF EXISTS invoices;
DROP TABLE IF EXISTS fee_structures;

CREATE TABLE fee_structures (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    program_id      BIGINT NOT NULL,
    academic_year   VARCHAR(20) NOT NULL COMMENT 'e.g. 2025-26',
    semester        INT NOT NULL,
    fee_type        VARCHAR(60) NOT NULL COMMENT 'TUITION | HOSTEL | LIBRARY | EXAM | MISC',
    amount          DECIMAL(12,2) NOT NULL,
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_fs_program FOREIGN KEY (program_id) REFERENCES programs(id),
    UNIQUE KEY uq_fee_structure (program_id, academic_year, semester, fee_type)
);

CREATE TABLE invoices (
    id                  BIGINT PRIMARY KEY AUTO_INCREMENT,
    invoice_number      VARCHAR(40) NOT NULL UNIQUE,
    student_user_id     BIGINT NOT NULL,
    fee_structure_id    BIGINT NOT NULL,
    amount              DECIMAL(12,2) NOT NULL,
    due_date            DATE NOT NULL,
    status              VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING | PAID | OVERDUE | WAIVED | PARTIALLY_PAID',
    created_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_inv_student FOREIGN KEY (student_user_id)  REFERENCES users(id),
    CONSTRAINT fk_inv_fs      FOREIGN KEY (fee_structure_id) REFERENCES fee_structures(id),
    INDEX idx_inv_student (student_user_id),
    INDEX idx_inv_status  (status)
);

CREATE TABLE payments (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    invoice_id      BIGINT NOT NULL,
    amount_paid     DECIMAL(12,2) NOT NULL,
    payment_mode    VARCHAR(40) NOT NULL COMMENT 'ONLINE | CASH | CHEQUE | DD | NEFT | MOCK',
    transaction_ref VARCHAR(120) NULL,
    paid_at         TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    recorded_by     BIGINT NOT NULL COMMENT 'User who recorded this payment',
    CONSTRAINT fk_pay_invoice   FOREIGN KEY (invoice_id)   REFERENCES invoices(id),
    CONSTRAINT fk_pay_recorder  FOREIGN KEY (recorded_by)  REFERENCES users(id)
);
