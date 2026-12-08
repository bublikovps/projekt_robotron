-- ==========================================
-- Identity & Access Management Alignment
-- ==========================================

-- ------------------------------------------
-- Role descriptions
-- ------------------------------------------

UPDATE roles
SET description = 'Department Manager'
WHERE name = 'ROLE_MANAGER';

UPDATE roles
SET description = 'Identity and System Administrator'
WHERE name = 'ROLE_ADMIN';

UPDATE roles
SET description = 'Executive Director'
WHERE name = 'ROLE_DIRECTOR';

-- ------------------------------------------
-- Employee Lifecycle Permissions
-- ------------------------------------------

INSERT INTO permissions
(
    name,
    description
)
VALUES

(
    'EMPLOYEE_ACCOUNT_CREATE',
    'Mitarbeiterkonto erstellen'
),

(
    'EMPLOYEE_ACCOUNT_LOCK',
    'Mitarbeiterkonto sperren'
),

(
    'EMPLOYEE_ACCOUNT_UNLOCK',
    'Mitarbeiterkonto entsperren'
),

(
    'EMPLOYEE_ACCOUNT_RESET_PASSWORD',
    'Mitarbeiterpasswort zurücksetzen'
),

(
    'EMPLOYEE_ACCOUNT_FORCE_PASSWORD_CHANGE',
    'Passwortwechsel erzwingen'
),

(
    'EMPLOYEE_ACCOUNT_UNLINK',
    'Benutzerkonto von Mitarbeiter trennen'
)

ON CONFLICT (name)
DO NOTHING;

-- ------------------------------------------
-- ROLE_ADMIN
-- ------------------------------------------

INSERT INTO role_permissions
(
    role_id,
    permission_id
)
SELECT
    r.id,
    p.id
FROM roles r
JOIN permissions p
ON p.name IN
(
    'EMPLOYEE_ACCOUNT_CREATE',
    'EMPLOYEE_ACCOUNT_LOCK',
    'EMPLOYEE_ACCOUNT_UNLOCK',
    'EMPLOYEE_ACCOUNT_RESET_PASSWORD',
    'EMPLOYEE_ACCOUNT_FORCE_PASSWORD_CHANGE',
    'EMPLOYEE_ACCOUNT_UNLINK'
)
WHERE r.name = 'ROLE_ADMIN'
ON CONFLICT DO NOTHING;

-- ------------------------------------------
-- ROLE_DIRECTOR
-- ------------------------------------------

INSERT INTO role_permissions
(
    role_id,
    permission_id
)
SELECT
    r.id,
    p.id
FROM roles r
JOIN permissions p
ON p.name IN
(
    'EMPLOYEE_ACCOUNT_CREATE',
    'EMPLOYEE_ACCOUNT_LOCK',
    'EMPLOYEE_ACCOUNT_UNLOCK',
    'EMPLOYEE_ACCOUNT_RESET_PASSWORD',
    'EMPLOYEE_ACCOUNT_FORCE_PASSWORD_CHANGE',
    'EMPLOYEE_ACCOUNT_UNLINK'
)
WHERE r.name = 'ROLE_DIRECTOR'
ON CONFLICT DO NOTHING;