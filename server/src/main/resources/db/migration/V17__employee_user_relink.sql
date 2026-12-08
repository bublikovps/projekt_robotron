-- ==========================================
-- V17 Employee User Relink
-- ==========================================

UPDATE employee e
SET
    user_id = u.id,
    account_created = TRUE
FROM users u
WHERE LOWER(TRIM(e.email))
      =
      LOWER(TRIM(u.email))
AND e.user_id IS NULL;