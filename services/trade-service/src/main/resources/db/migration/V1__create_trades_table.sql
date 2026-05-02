CREATE TABLE trades (
    id UUID NOT NULL,
    buy_order_id UUID NOT NULL,
    sell_order_id UUID NOT NULL,
    buyer_id UUID NOT NULL,
    seller_id UUID NOT NULL,
    symbol VARCHAR(20) NOT NULL,
    price NUMERIC(38, 18) NOT NULL DEFAULT 0,
    amount NUMERIC(38, 18) NOT NULL DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,

    CONSTRAINT pk_trades PRIMARY KEY (id)
);


CREATE INDEX idx_trades_symbol_executed ON trades(symbol, created_at DESC);
CREATE INDEX idx_trades_buyer_id ON trades(buyer_id);
CREATE INDEX idx_trades_seller_id ON trades(seller_id);