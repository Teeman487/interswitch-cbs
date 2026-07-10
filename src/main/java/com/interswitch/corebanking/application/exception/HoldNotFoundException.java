package com.interswitch.corebanking.application.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when hold is not found.
 * Returns: 404 HOLD_NOT_FOUND
 */
public class HoldNotFoundException extends CbsException {

    public HoldNotFoundException(String holdId) {
        super("Hold not found: " + holdId, HttpStatus.NOT_FOUND, "HOLD_NOT_FOUND");
    }
}
