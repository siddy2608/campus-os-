INSERT INTO permissions (name, description) VALUES
    ('ADMISSIONS_VIEW', 'View admission applications'),
    ('ADMISSIONS_EDIT', 'Create and update admission applications'),
    ('FEES_MANAGE', 'Manage fees and invoices'),
    ('EXAM_MODIFY', 'Manage exams and marks'),
    ('PLACEMENT_MANAGE', 'Manage placement drives and offers'),
    ('HOSTEL_MANAGE', 'Manage hostel rooms and allocations'),
    ('AUDIT_VIEW', 'View audit trails'),
    ('REPORT_VIEW', 'View operational reports')
ON DUPLICATE KEY UPDATE description = VALUES(description);

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r
CROSS JOIN permissions p
WHERE r.name = 'ADMIN'
ON DUPLICATE KEY UPDATE role_id = role_id;

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r JOIN permissions p
WHERE r.name = 'FACULTY' AND p.name IN ('ADMISSIONS_VIEW', 'ADMISSIONS_EDIT', 'EXAM_MODIFY', 'REPORT_VIEW')
ON DUPLICATE KEY UPDATE role_id = role_id;

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r JOIN permissions p
WHERE r.name = 'STUDENT' AND p.name IN ('ADMISSIONS_VIEW')
ON DUPLICATE KEY UPDATE role_id = role_id;
