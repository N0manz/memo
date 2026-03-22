-- ============================================================
--  memo — database initialisation
-- ============================================================

-- 1. roles
CREATE TABLE IF NOT EXISTS roles (
    id   BIGSERIAL PRIMARY KEY,
    name VARCHAR(32) NOT NULL UNIQUE   -- GUEST | APP_USER | ADMIN
);

-- 2. users
CREATE TABLE IF NOT EXISTS users (
    id            BIGSERIAL PRIMARY KEY,
    username      VARCHAR(64)  NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    is_banned     BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

-- 3. user_roles  (join table — table #3)
CREATE TABLE IF NOT EXISTS user_roles (
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role_id BIGINT NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id)
);

-- 4. notes
CREATE TABLE IF NOT EXISTS notes (
    id         BIGSERIAL PRIMARY KEY,
    user_id    BIGINT       NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    content    TEXT         NOT NULL,
    is_visible BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

-- 5. pins
CREATE TABLE IF NOT EXISTS pins (
    id        BIGSERIAL PRIMARY KEY,
    user_id   BIGINT      NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    note_id   BIGINT      NOT NULL REFERENCES notes(id) ON DELETE CASCADE,
    pinned_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (user_id, note_id)
);

-- ── Indexes ─────────────────────────────────────────────────
CREATE INDEX IF NOT EXISTS idx_notes_user_id    ON notes(user_id);
CREATE INDEX IF NOT EXISTS idx_notes_created_at ON notes(created_at DESC);
CREATE INDEX IF NOT EXISTS idx_pins_user_id     ON pins(user_id);

-- ── Seed roles ───────────────────────────────────────────────
INSERT INTO roles (name) VALUES ('GUEST')    ON CONFLICT (name) DO NOTHING;
INSERT INTO roles (name) VALUES ('APP_USER') ON CONFLICT (name) DO NOTHING;
INSERT INTO roles (name) VALUES ('ADMIN')    ON CONFLICT (name) DO NOTHING;

-- ── Seed admin user (password: admin123 — change immediately) ──
-- BCrypt hash of "admin123"
INSERT INTO users (username, password_hash)
VALUES ('admin', '$2a$12$RnVjOTM2ZDQ1ZWEwODJhOeKl9xkLvqBvZbYGriTnmCMWEqpqC6Pqe')
ON CONFLICT (username) DO NOTHING;

-- Assign ADMIN + APP_USER + GUEST to admin
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r
WHERE u.username = 'admin' AND r.name IN ('ADMIN','APP_USER','GUEST')
ON CONFLICT DO NOTHING;
