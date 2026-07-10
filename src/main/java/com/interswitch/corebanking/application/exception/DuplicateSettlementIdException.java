package com.interswitch.corebanking.application.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when settlement ID already exists.
 * Returns: 409 DUPLICATE_SETTLEMENT_ID
 */
public class DuplicateSettlementIdException extends CbsException {

    public DuplicateSettlementIdException(String settlementId) {
        super("Settlement ID already exists: " + settlementId, HttpStatus.CONFLICT, "DUPLICATE_SETTLEMENT_ID");
    }
}
