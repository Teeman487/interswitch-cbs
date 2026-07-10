-- V2: Create holds table
-- Purpose: Represents an authorization hold (fund reservation).

CREATE TABLE holds (
    id VARCHAR(36) PRIMARY KEY,
    account_id VARCHAR(36) NOT NULL REFERENCES accounts(id),
    authorization_code VARCHAR(20) NOT NULL UNIQUE,
    amount DECIMAL(19, 2) NOT NULL,
    settled_amount DECIMAL(19, 2),
    voided_amount DECIMAL(19, 2),
    currency VARCHAR(3) NOT NULL,
    channel VARCHAR(10) NOT NULL,
    merchant_name VARCHAR(40),
    merchant_category_code VARCHAR(4),
    terminal_id VARCHAR(8),
    status VARCHAR(10) NOT NULL DEFAULT 'ACTIVE',
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    settled_at TIMESTAMP WITH TIME ZONE,
    voided_at TIMESTAMP WITH TIME ZONE,
    void_reason VARCHAR(50),
    settlement_id VARCHAR(36),
    debit_entry_id VARCHAR(36),
    credit_entry_id VARCHAR(36),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

-- Indexes
CREATE INDEX idx_holds_account_id ON holds(account_id);
CREATE INDEX idx_holds_status ON holds(status);
CREATE INDEX idx_holds_expires_at ON holds(expires_at);

-- Comments
COMMENT ON TABLE holds IS 'Authorization holds / fund reservations';
COMMENT ON COLUMN holds.authorization_code IS 'Shared key with CMS and Capstone';
COMMENT ON COLUMN holds.status IS 'ACTIVE, SETTLED, VOIDED, or EXPIRED';
