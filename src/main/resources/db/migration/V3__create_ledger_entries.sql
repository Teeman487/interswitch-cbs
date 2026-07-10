-- V3: Create ledger_entries table
-- Purpose: Immutable double-entry bookkeeping record.

CREATE TABLE ledger_entries (
    id VARCHAR(36) PRIMARY KEY,
    account_id VARCHAR(36) NOT NULL REFERENCES accounts(id),
    authorization_code VARCHAR(20) NOT NULL,
    settlement_id VARCHAR(36) NOT NULL,
    entry_type VARCHAR(10) NOT NULL,
    amount DECIMAL(19, 2) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    description VARCHAR(255) NOT NULL,
    balance_after_entry DECIMAL(19, 2) NOT NULL,
    posted_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

-- Indexes
CREATE INDEX idx_ledger_account_id ON ledger_entries(account_id);
CREATE INDEX idx_ledger_auth_code ON ledger_entries(authorization_code);
CREATE INDEX idx_ledger_settlement_id ON ledger_entries(settlement_id);
CREATE INDEX idx_ledger_entry_type ON ledger_entries(entry_type);
CREATE INDEX idx_ledger_posted_at ON ledger_entries(posted_at);

-- Comments
COMMENT ON TABLE ledger_entries IS 'Immutable double-entry bookkeeping records';
COMMENT ON COLUMN ledger_entries.entry_type IS 'DEBIT or CREDIT';
COMMENT ON COLUMN ledger_entries.balance_after_entry IS 'Running balance snapshot';
COMMENT ON COLUMN ledger_entries.posted_at IS 'Timestamp when entry was posted, immutable';
