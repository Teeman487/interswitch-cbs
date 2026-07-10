package com.interswitch.corebanking.application.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when settlement amount exceeds hold amount.
 * Returns: 422 SETTLEMENT_AMOUNT_EXCEEDS_HOLD
 */
public class SettlementAmountExceedsHoldException extends CbsException {

    public SettlementAmountExceedsHoldException(String holdId) {
        super("Settlement amount exceeds hold amount: " + holdId, HttpStatus.UNPROCESSABLE_ENTITY, "SETTLEMENT_AMOUNT_EXCEEDS_HOLD");
    }
}
