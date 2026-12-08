ALTER TABLE employee
ADD COLUMN account_created_at TIMESTAMP;

ALTER TABLE employee
ADD COLUMN account_linked_at TIMESTAMP;

COMMENT ON COLUMN employee.account_created_at IS
'Date when a user account was created';

COMMENT ON COLUMN employee.account_linked_at IS
'Date when an account was linked to the employee';