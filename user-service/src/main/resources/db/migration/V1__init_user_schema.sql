CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE users (
                       id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                       email           VARCHAR(255) NOT NULL,
                       password_hash   VARCHAR(255) NOT NULL,
                       full_name       VARCHAR(255) NOT NULL,
                       phone           VARCHAR(32),
                       role            VARCHAR(32)  NOT NULL,
                       status          VARCHAR(32)  NOT NULL DEFAULT 'ACTIVE',
                       created_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
                       updated_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
                       CONSTRAINT uk_users_email UNIQUE (email),
                       CONSTRAINT ck_users_role   CHECK (role   IN ('CUSTOMER','ORGANIZER','ADMIN','GATE_AGENT')),
                       CONSTRAINT ck_users_status CHECK (status IN ('ACTIVE','DISABLED'))
);

CREATE INDEX idx_users_role ON users(role);

CREATE TABLE refresh_tokens (
                                id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                user_id      UUID         NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                                token_hash   VARCHAR(128) NOT NULL,
                                expires_at   TIMESTAMPTZ  NOT NULL,
                                revoked      BOOLEAN      NOT NULL DEFAULT FALSE,
                                created_at   TIMESTAMPTZ  NOT NULL DEFAULT now(),
                                CONSTRAINT uk_refresh_token_hash UNIQUE (token_hash)
);

CREATE INDEX idx_refresh_user ON refresh_tokens(user_id);