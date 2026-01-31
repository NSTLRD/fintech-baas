-- Convert all ID columns from VARCHAR(255) to UUID type
-- This aligns with the Java entity changes where String id became UUID id

-- User schema
ALTER TABLE user_schema.users 
ALTER COLUMN id TYPE UUID USING id::UUID;

-- Wallet schema
ALTER TABLE wallet_schema.wallets 
ALTER COLUMN id TYPE UUID USING id::UUID,
ALTER COLUMN user_id TYPE UUID USING user_id::UUID;

ALTER TABLE wallet_schema.wallet_transactions 
ALTER COLUMN id TYPE UUID USING id::UUID,
ALTER COLUMN wallet_id TYPE UUID USING wallet_id::UUID;

-- Investment schema
ALTER TABLE investment_schema.investment_accounts 
ALTER COLUMN id TYPE UUID USING id::UUID,
ALTER COLUMN user_id TYPE UUID USING user_id::UUID;

ALTER TABLE investment_schema.trade_orders 
ALTER COLUMN id TYPE UUID USING id::UUID,
ALTER COLUMN investment_account_id TYPE UUID USING investment_account_id::UUID;

ALTER TABLE investment_schema.positions 
ALTER COLUMN id TYPE UUID USING id::UUID,
ALTER COLUMN investment_account_id TYPE UUID USING investment_account_id::UUID;

-- Remittance schema
ALTER TABLE remittance_schema.beneficiaries 
ALTER COLUMN id TYPE UUID USING id::UUID,
ALTER COLUMN user_id TYPE UUID USING user_id::UUID;

ALTER TABLE remittance_schema.remittances 
ALTER COLUMN id TYPE UUID USING id::UUID,
ALTER COLUMN user_id TYPE UUID USING user_id::UUID,
ALTER COLUMN beneficiary_id TYPE UUID USING beneficiary_id::UUID;

-- Audit schema (already UUID but ensure consistency)
-- audit_logs.id is already UUID, no change needed