package com.interswitch.corebanking.application.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when hold is already settled.
 * Returns: 409 HOLD_ALREADY_SETTLED
 */
public class HoldAlreadySettledException extends CbsException {

    public HoldAlreadySettledException(String holdId) {
        super("Hold already settled: " + holdId, HttpStatus.CONFLICT, "HOLD_ALREADY_SETTLED");
    }
}
