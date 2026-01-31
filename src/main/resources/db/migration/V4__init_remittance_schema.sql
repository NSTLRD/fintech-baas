CREATE SCHEMA IF NOT EXISTS remittance_schema;

CREATE TABLE remittance_schema.beneficiaries (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    country VARCHAR(2) NOT NULL,
    payout_method VARCHAR(20) NOT NULL,
    account_details TEXT NOT NULL, -- JSON
    active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    CONSTRAINT fk_beneficiary_user FOREIGN KEY (user_id) REFERENCES user_schema.users(id)
);

CREATE INDEX idx_beneficiary_user ON remittance_schema.beneficiaries(user_id);

CREATE TABLE remittance_schema.remittances (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    beneficiary_id UUID NOT NULL,
    felix_transaction_id VARCHAR(255) NOT NULL,
    source_amount DECIMAL(19,2) NOT NULL,
    source_currency VARCHAR(10) NOT NULL,
    destination_amount DECIMAL(19,2) NOT NULL,
    destination_currency VARCHAR(10) NOT NULL,
    exchange_rate DECIMAL(19,6) NOT NULL,
    fee DECIMAL(19,2) NOT NULL,
    status VARCHAR(20) NOT NULL,
    status_details TEXT,
    completed_at TIMESTAMP,
    failure_reason TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    CONSTRAINT fk_remittance_user FOREIGN KEY (user_id) REFERENCES user_schema.users(id),
    CONSTRAINT fk_remittance_beneficiary FOREIGN KEY (beneficiary_id)
        REFERENCES remittance_schema.beneficiaries(id)
);

CREATE INDEX idx_remittance_user ON remittance_schema.remittances(user_id);
CREATE INDEX idx_remittance_status ON remittance_schema.remittances(status);
CREATE INDEX idx_remittance_created ON remittance_schema.remittances(created_at DESC);