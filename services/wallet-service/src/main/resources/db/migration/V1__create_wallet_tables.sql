-- ============================================================
-- V1: Wallet ve Balance tabloları
-- ============================================================

CREATE TABLE wallets (
    id          UUID            PRIMARY KEY,
    user_id     UUID            NOT NULL,
    status      VARCHAR(20)     NOT NULL DEFAULT 'ACTIVE',
    created_at  TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version     BIGINT          NOT NULL DEFAULT 0,

    CONSTRAINT chk_wallets_status CHECK (status IN ('ACTIVE', 'FROZEN'))
);

CREATE UNIQUE INDEX idx_wallets_user_id ON wallets(user_id);
CREATE INDEX idx_wallets_status ON wallets(status);

COMMENT ON TABLE wallets IS 'Kullanıcı cüzdanları — bir kullanıcı için bir cüzdan';

-- ============================================================

CREATE TABLE balances (
    id                  UUID            PRIMARY KEY,
    wallet_id           UUID            NOT NULL,
    asset               VARCHAR(10)     NOT NULL,
    available_amount    NUMERIC(36, 18) NOT NULL DEFAULT 0,
    locked_amount       NUMERIC(36, 18) NOT NULL DEFAULT 0,
    created_at          TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version             BIGINT          NOT NULL DEFAULT 0,

    CONSTRAINT fk_balances_wallet
        FOREIGN KEY (wallet_id) REFERENCES wallets(id) ON DELETE CASCADE,

    CONSTRAINT chk_balances_available_non_negative CHECK (available_amount >= 0),
    CONSTRAINT chk_balances_locked_non_negative CHECK (locked_amount >= 0)
);

CREATE UNIQUE INDEX idx_balances_wallet_asset ON balances(wallet_id, asset);
CREATE INDEX idx_balances_wallet_id ON balances(wallet_id);

COMMENT ON TABLE balances IS 'Cüzdan bakiyeleri — her asset için ayrı kayıt';
COMMENT ON COLUMN balances.available_amount IS 'Kullanılabilir bakiye';
COMMENT ON COLUMN balances.locked_amount IS 'Açık emirler için kilitli bakiye';