package com.interswitch.corebanking.application.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when hold is expired.
 * Returns: 422 HOLD_EXPIRED
 */
public class HoldExpiredException extends CbsException {

    public HoldExpiredException(String holdId) {
        super("Hold has expired: " + holdId, HttpStatus.UNPROCESSABLE_ENTITY, "HOLD_EXPIRED");
    }
}
