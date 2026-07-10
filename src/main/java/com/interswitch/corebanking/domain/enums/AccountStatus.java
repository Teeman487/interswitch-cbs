package com.interswitch.corebanking.domain.enums;

/**
 * Account status enum as per LLD specification.
 * ACTIVE    : normal operation, holds and debits allowed
 * FROZEN    : regulatory hold, no debits, no credits
 * SUSPENDED : bank suspension, no debits, credits allowed
 * CLOSED    : permanently closed, no operations
 */
public enum AccountStatus {
    ACTIVE,
    FROZEN,
    SUSPENDED,
    CLOSED
}
