INSERT INTO roles (name, description) VALUES
    ('ADMIN', 'Administrator role'),
    ('FACULTY', 'Faculty role'),
    ('STUDENT', 'Student role')
ON DUPLICATE KEY UPDATE description = VALUES(description);

INSERT INTO departments (code, name, active) VALUES
    ('CSE', 'Computer Science and Engineering', TRUE),
    ('ECE', 'Electronics and Communication Engineering', TRUE),
    ('BUS', 'School of Business', TRUE)
ON DUPLICATE KEY UPDATE name = VALUES(name), active = VALUES(active);

INSERT INTO programs (code, name, level, duration_semesters, department_id)
SELECT 'BTECH-CSE', 'B.Tech Computer Science', 'UNDERGRADUATE', 8, d.id
FROM departments d WHERE d.code = 'CSE'
ON DUPLICATE KEY UPDATE name = VALUES(name), level = VALUES(level), duration_semesters = VALUES(duration_semesters);

INSERT INTO programs (code, name, level, duration_semesters, department_id)
SELECT 'MBA', 'Master of Business Administration', 'POSTGRADUATE', 4, d.id
FROM departments d WHERE d.code = 'BUS'
ON DUPLICATE KEY UPDATE name = VALUES(name), level = VALUES(level), duration_semesters = VALUES(duration_semesters);

INSERT INTO academic_programs (code, name, degree_level) VALUES
    ('BTECH-CSE', 'B.Tech Computer Science', 'UNDERGRADUATE'),
    ('MBA', 'Master of Business Administration', 'POSTGRADUATE')
ON DUPLICATE KEY UPDATE name = VALUES(name), degree_level = VALUES(degree_level);
