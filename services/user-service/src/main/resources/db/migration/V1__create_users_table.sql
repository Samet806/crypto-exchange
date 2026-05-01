-- ============================================================
-- V1: Create users table
-- ============================================================

CREATE TABLE users (
    id              UUID            PRIMARY KEY,
    email           VARCHAR(255)    NOT NULL,
    password_hash   VARCHAR(255)    NOT NULL,
    first_name      VARCHAR(100),
    last_name       VARCHAR(100),
    status          VARCHAR(20)     NOT NULL DEFAULT 'PENDING_VERIFICATION',
    role            VARCHAR(20)     NOT NULL DEFAULT 'USER',
    email_verified  BOOLEAN         NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version         BIGINT          NOT NULL DEFAULT 0,

    -- Status değerleri sadece bu enum'da olabilir
    CONSTRAINT chk_users_status CHECK (status IN ('PENDING_VERIFICATION', 'ACTIVE', 'SUSPENDED', 'BANNED')),

    -- Role değerleri sadece bu enum'da olabilir
    CONSTRAINT chk_users_role CHECK (role IN ('USER', 'ADMIN'))
);

-- Email ile arama hızlı olsun ve aynı email iki kez girilemesin
CREATE UNIQUE INDEX idx_users_email ON users(email);

-- Status bazlı sorgular için index (ileride "tüm aktif kullanıcılar" gibi sorgular)
CREATE INDEX idx_users_status ON users(status);

-- Açıklayıcı yorumlar (DB'yi sonra inceleyenler için)
COMMENT ON TABLE users IS 'Kripto borsası kullanıcıları';
COMMENT ON COLUMN users.password_hash IS 'BCrypt ile hashlenmiş şifre, asla plain text saklanmaz';
COMMENT ON COLUMN users.status IS 'Kullanıcı hesap durumu';
COMMENT ON COLUMN users.version IS 'Optimistic locking için versiyon numarası';