-- ============================================================
-- V2: Create verification_tokens table
-- Email verification ve password reset için ortak token tablosu
-- ============================================================

CREATE TABLE verification_tokens (
    id              UUID            PRIMARY KEY,
    user_id         UUID            NOT NULL,
    token           VARCHAR(255)    NOT NULL,
    token_type      VARCHAR(30)     NOT NULL,
    expires_at      TIMESTAMP       NOT NULL,
    used_at         TIMESTAMP,
    created_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_verification_tokens_user
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,

    CONSTRAINT chk_verification_tokens_type
        CHECK (token_type IN ('EMAIL_VERIFICATION', 'PASSWORD_RESET'))
);

CREATE UNIQUE INDEX idx_verification_tokens_token ON verification_tokens(token);

CREATE INDEX idx_verification_tokens_user_id ON verification_tokens(user_id);

CREATE INDEX idx_verification_tokens_expires_at ON verification_tokens(expires_at);

COMMENT ON TABLE verification_tokens IS 'Email verification ve password reset token''ları';
COMMENT ON COLUMN verification_tokens.token IS 'UUID veya base64 random string, kullanıcıya gönderilen token';
COMMENT ON COLUMN verification_tokens.token_type IS 'EMAIL_VERIFICATION veya PASSWORD_RESET';
COMMENT ON COLUMN verification_tokens.used_at IS 'Token kullanılma zamanı, NULL ise henüz kullanılmamış';