CREATE SCHEMA IF NOT EXISTS wallet_schema;

CREATE TABLE wallet_schema.wallets (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    tatum_account_id VARCHAR(255) NOT NULL UNIQUE,
    currency VARCHAR(10) NOT NULL DEFAULT 'USDC',
    balance DECIMAL(19,6) NOT NULL DEFAULT 0,
    active BOOLEAN NOT NULL DEFAULT true,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    CONSTRAINT fk_wallet_user FOREIGN KEY (user_id) REFERENCES user_schema.users(id)
);

CREATE INDEX idx_wallet_user ON wallet_schema.wallets(user_id);

CREATE TABLE wallet_schema.wallet_transactions (
    id UUID PRIMARY KEY,
    wallet_id UUID NOT NULL,
    type VARCHAR(30) NOT NULL,
    amount DECIMAL(19,6) NOT NULL,
    fee DECIMAL(19,6) DEFAULT 0,
    currency VARCHAR(10) NOT NULL DEFAULT 'USDC',
    status VARCHAR(20) NOT NULL,
    tx_hash VARCHAR(255),
    to_wallet_id UUID,
    to_address VARCHAR(255),
    metadata TEXT,
    completed_at TIMESTAMP,
    failure_reason TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    CONSTRAINT fk_transaction_wallet FOREIGN KEY (wallet_id) REFERENCES wallet_schema.wallets(id)
);

CREATE INDEX idx_transaction_wallet ON wallet_schema.wallet_transactions(wallet_id);
CREATE INDEX idx_transaction_status ON wallet_schema.wallet_transactions(status);
CREATE INDEX idx_transaction_created ON wallet_schema.wallet_transactions(created_at DESC);
CREATE INDEX idx_transaction_type ON wallet_schema.wallet_transactions(type);