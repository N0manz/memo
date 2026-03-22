-- ============================================================
--  memo — PostgreSQL setup (v2 — includes note_branches)
--  Run as a superuser: psql -U postgres -f memo_setup.sql
-- ============================================================


-- ── 1. Database & user ───────────────────────────────────────
CREATE USER memo_user WITH PASSWORD 'memo_pass';

CREATE DATABASE memo_db
    WITH OWNER = memo_user
    ENCODING = 'UTF8'
    LC_COLLATE = 'en_US.UTF-8'
    LC_CTYPE = 'en_US.UTF-8'
    TEMPLATE = template0;

GRANT ALL PRIVILEGES ON DATABASE memo_db TO memo_user;

\connect memo_db memo_user


-- ── 2. Tables ────────────────────────────────────────────────

-- Table 1: roles
CREATE TABLE roles (
    id   BIGSERIAL   PRIMARY KEY,
    name VARCHAR(32) NOT NULL UNIQUE
);

-- Table 2: users
CREATE TABLE users (
    id            BIGSERIAL    PRIMARY KEY,
    username      VARCHAR(64)  NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    is_banned     BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

-- Table 3: user_roles
CREATE TABLE user_roles (
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role_id BIGINT NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id)
);

-- Table 4: notes
CREATE TABLE notes (
    id         BIGSERIAL   PRIMARY KEY,
    user_id    BIGINT      NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    content    TEXT        NOT NULL,
    is_visible BOOLEAN     NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Table 5: pins
CREATE TABLE pins (
    id        BIGSERIAL   PRIMARY KEY,
    user_id   BIGINT      NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    note_id   BIGINT      NOT NULL REFERENCES notes(id) ON DELETE CASCADE,
    pinned_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (user_id, note_id)
);

-- Table 6: note_branches
--   root_note_id   → the original note this whole tree started from
--   parent_note_id → the note this branch was created from (direct parent)
--   child_note_id  → the new note created as the branch
--   created_by     → user who performed the branch/fork
--   branch_name    → label, e.g. "alternative ending", "fork by alice"
CREATE TABLE note_branches (
    id             BIGSERIAL    PRIMARY KEY,
    root_note_id   BIGINT       NOT NULL REFERENCES notes(id) ON DELETE CASCADE,
    parent_note_id BIGINT       NOT NULL REFERENCES notes(id) ON DELETE CASCADE,
    child_note_id  BIGINT       NOT NULL REFERENCES notes(id) ON DELETE CASCADE,
    branch_name    VARCHAR(128) NOT NULL DEFAULT 'branch',
    created_by     BIGINT       NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    created_at     TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    UNIQUE (parent_note_id, child_note_id)
);


-- ── 3. Indexes ───────────────────────────────────────────────
CREATE INDEX idx_notes_user_id       ON notes(user_id);
CREATE INDEX idx_notes_created_at    ON notes(created_at DESC);
CREATE INDEX idx_pins_user_id        ON pins(user_id);
CREATE INDEX idx_branches_root       ON note_branches(root_note_id);
CREATE INDEX idx_branches_parent     ON note_branches(parent_note_id);
CREATE INDEX idx_branches_child      ON note_branches(child_note_id);
CREATE INDEX idx_branches_created_by ON note_branches(created_by);


-- ── 4. Seed roles ────────────────────────────────────────────
INSERT INTO roles (name) VALUES ('GUEST');
INSERT INTO roles (name) VALUES ('APP_USER');
INSERT INTO roles (name) VALUES ('ADMIN');


-- ── 5. Seed admin account ────────────────────────────────────
-- Default password: admin123
INSERT INTO users (username, password_hash)
VALUES (
    'admin',
    '$2a$12$RnVjOTM2ZDQ1ZWEwODJhOeKl9xkLvqBvZbYGriTnmCMWEqpqC6Pqe'
);

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id
FROM   users u, roles r
WHERE  u.username = 'admin'
AND    r.name IN ('GUEST', 'APP_USER', 'ADMIN');
