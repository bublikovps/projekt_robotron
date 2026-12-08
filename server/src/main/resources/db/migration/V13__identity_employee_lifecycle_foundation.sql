/*
===========================================================
V13
Identity Employee Lifecycle Foundation
===========================================================
*/

ALTER TABLE employee
ADD COLUMN user_id BIGINT;

ALTER TABLE employee
ADD COLUMN account_created BOOLEAN
NOT NULL DEFAULT FALSE;

ALTER TABLE employee
ADD CONSTRAINT fk_employee_user
FOREIGN KEY (user_id)
REFERENCES users(id);

ALTER TABLE employee
ADD CONSTRAINT uq_employee_user
UNIQUE (user_id);

COMMENT ON COLUMN employee.user_id IS
'Optional linked user account';

COMMENT ON COLUMN employee.account_created IS
'Indicates whether an Employee owns a User account';