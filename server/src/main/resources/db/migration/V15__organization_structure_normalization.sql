-- ==========================================
-- V15 Organization Structure Normalization
-- ==========================================

-- Departments

UPDATE department
SET
    name = 'IT Department',
    description = 'Information Technology'
WHERE department_code = 'IT';

UPDATE department
SET
    name = 'Human Resources',
    description = 'Human Resources Department'
WHERE department_code = 'HR';

UPDATE department
SET
    name = 'Finance Department',
    description = 'Finance and Accounting'
WHERE department_code = 'FIN';

INSERT INTO department
(
    department_code,
    name,
    description
)
VALUES
(
    'SAL',
    'Sales Department',
    'Sales and Customer Management'
)
ON CONFLICT (department_code)
DO NOTHING;

-- ==========================================
-- Demo Employee Realignment
-- ==========================================

UPDATE employee
SET
    position = 'Director'
WHERE employee_number = 'EMP-001';

UPDATE employee
SET
    position = 'IT Administrator'
WHERE employee_number = 'EMP-002';

UPDATE employee
SET
    department_id =
    (
        SELECT id
        FROM department
        WHERE department_code = 'SAL'
    ),
    position = 'Sales Manager'
WHERE employee_number = 'EMP-003';

UPDATE employee
SET
    active = false,
    position = 'Legacy Demo Record'
WHERE employee_number = 'EMP-004';
