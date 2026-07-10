package com.interswitch.corebanking.domain.enums;

/**
 * Void reason enum as per LLD specification.
 */
public enum VoidReason {
    SAGA_COMPENSATION,
    SETTLEMENT_FAILURE,
    EXPIRED,
    CARDHOLDER_REQUEST,
    DUPLICATE_HOLD
}
