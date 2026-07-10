-- V1: Create accounts table
-- Purpose: Master record of a cardholder's bank account.

CREATE TABLE accounts (
    id VARCHAR(36) PRIMARY KEY,
    account_number VARCHAR(10) NOT NULL UNIQUE,
    owner_id VARCHAR(36) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    balance DECIMAL(19, 2) NOT NULL DEFAULT 0.00,
    overdraft_limit DECIMAL(19, 2) NOT NULL DEFAULT 0.00,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

-- Indexes
CREATE INDEX idx_owner_id ON accounts(owner_id);

-- Comments
COMMENT ON TABLE accounts IS 'Master record of a cardholder bank account';
COMMENT ON COLUMN accounts.id IS 'UUID primary key';
COMMENT ON COLUMN accounts.account_number IS '10-digit NUBAN, unique';
COMMENT ON COLUMN accounts.owner_id IS 'User ID from user-service';
COMMENT ON COLUMN accounts.balance IS 'Posted ledger balance';
COMMENT ON COLUMN accounts.overdraft_limit IS 'Overdraft limit (0.00 = no overdraft)';
COMMENT ON COLUMN accounts.status IS 'ACTIVE, FROZEN, SUSPENDED, or CLOSED';
