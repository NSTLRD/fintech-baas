CREATE SCHEMA IF NOT EXISTS investment_schema;

CREATE TABLE investment_schema.investment_accounts (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL UNIQUE,
    alpaca_account_id VARCHAR(255) NOT NULL UNIQUE,
    status VARCHAR(20) NOT NULL,
    approved_at TIMESTAMP,
    closed_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    CONSTRAINT fk_investment_user FOREIGN KEY (user_id) REFERENCES user_schema.users(id)
);

CREATE INDEX idx_investment_user ON investment_schema.investment_accounts(user_id);

CREATE TABLE investment_schema.positions (
    id UUID PRIMARY KEY,
    investment_account_id UUID NOT NULL,
    symbol VARCHAR(10) NOT NULL,
    quantity DECIMAL(19,6) NOT NULL,
    average_price DECIMAL(19,2) NOT NULL,
    current_price DECIMAL(19,2),
    market_value DECIMAL(19,2),
    last_synced_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    CONSTRAINT fk_position_account FOREIGN KEY (investment_account_id)
        REFERENCES investment_schema.investment_accounts(id),
    CONSTRAINT uk_position_account_symbol UNIQUE (investment_account_id, symbol)
);

CREATE INDEX idx_position_account ON investment_schema.positions(investment_account_id);

CREATE TABLE investment_schema.trade_orders (
    id UUID PRIMARY KEY,
    investment_account_id UUID NOT NULL,
    alpaca_order_id VARCHAR(255) NOT NULL,
    symbol VARCHAR(10) NOT NULL,
    side VARCHAR(10) NOT NULL,
    type VARCHAR(10) NOT NULL,
    quantity DECIMAL(19,6) NOT NULL,
    limit_price DECIMAL(19,2),
    filled_price DECIMAL(19,2),
    filled_quantity DECIMAL(19,6),
    status VARCHAR(20) NOT NULL,
    submitted_at TIMESTAMP,
    filled_at TIMESTAMP,
    failure_reason TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    CONSTRAINT fk_order_account FOREIGN KEY (investment_account_id)
        REFERENCES investment_schema.investment_accounts(id)
);

CREATE INDEX idx_order_account ON investment_schema.trade_orders(investment_account_id);
CREATE INDEX idx_order_status ON investment_schema.trade_orders(status);
CREATE INDEX idx_order_created ON investment_schema.trade_orders(created_at DESC);