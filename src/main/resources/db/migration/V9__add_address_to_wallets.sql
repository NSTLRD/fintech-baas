-- Add address column to wallets table
ALTER TABLE wallet_schema.wallets 
ADD COLUMN address VARCHAR(255);

-- Add index for address lookups
CREATE INDEX idx_wallet_address ON wallet_schema.wallets(address);
