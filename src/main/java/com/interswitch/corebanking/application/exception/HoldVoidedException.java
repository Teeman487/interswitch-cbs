package com.interswitch.corebanking.application.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when hold is voided.
 * Returns: 422 HOLD_VOIDED
 */
public class HoldVoidedException extends CbsException {

    public HoldVoidedException(String holdId) {
        super("Hold has been voided: " + holdId, HttpStatus.UNPROCESSABLE_ENTITY, "HOLD_VOIDED");
    }
}
