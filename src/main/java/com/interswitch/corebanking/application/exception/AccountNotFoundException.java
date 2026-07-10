package com.interswitch.corebanking.application.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when account is not found.
 * Returns: 404 ACCOUNT_NOT_FOUND
 */
public class AccountNotFoundException extends CbsException {

    public AccountNotFoundException(String accountId) {
        super("Account not found: " + accountId, HttpStatus.NOT_FOUND, "ACCOUNT_NOT_FOUND");
    }
}
