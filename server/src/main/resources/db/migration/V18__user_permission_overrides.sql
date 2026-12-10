CREATE TABLE IF NOT EXISTS user_permission_overrides (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    permission_id BIGINT NOT NULL REFERENCES permissions(id) ON DELETE CASCADE,
    effect VARCHAR(16) NOT NULL CHECK (effect IN ('GRANT', 'DENY')),
    CONSTRAINT uq_user_permission_override UNIQUE (user_id, permission_id)
);

CREATE INDEX IF NOT EXISTS idx_upo_user_id ON user_permission_overrides(user_id);
CREATE INDEX IF NOT EXISTS idx_upo_permission_id ON user_permission_overrides(permission_id);
