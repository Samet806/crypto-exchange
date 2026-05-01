CREATE TABLE wallet_transactions (
    id UUID PRIMARY KEY,
    wallet_id UUID NOT NULL,
    asset VARCHAR(10) NOT NULL,
    amount NUMERIC(36, 18) NOT NULL,
    type VARCHAR(20) NOT NULL,
    reference_id VARCHAR(100),
    balance_before NUMERIC(36, 18),
    balance_after NUMERIC(36, 18),
    created_at TIMESTAMP NOT NULL,
    
    CONSTRAINT fk_tx_wallet FOREIGN KEY (wallet_id) REFERENCES wallets(id)
);

CREATE INDEX idx_tx_wallet ON wallet_transactions(wallet_id);
CREATE INDEX idx_tx_reference ON wallet_transactions(reference_id);
CREATE INDEX idx_tx_created_at ON wallet_transactions(created_at DESC);