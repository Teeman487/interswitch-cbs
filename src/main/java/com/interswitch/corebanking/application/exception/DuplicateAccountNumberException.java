package com.interswitch.corebanking.application.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when account number already exists.
 * Returns: 409 DUPLICATE_ACCOUNT_NUMBER
 */
public class DuplicateAccountNumberException extends CbsException {

    public DuplicateAccountNumberException(String accountNumber) {
        super("Account number already exists: " + accountNumber, HttpStatus.CONFLICT, "DUPLICATE_ACCOUNT_NUMBER");
    }
}
