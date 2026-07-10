package com.interswitch.corebanking.domain.enums;

/**
 * Ledger entry type enum as per LLD specification.
 * DEBIT  : reduces account balance (money leaving)
 * CREDIT : increases account balance (money arriving)
 */
public enum EntryType {
    DEBIT,
    CREDIT
}
