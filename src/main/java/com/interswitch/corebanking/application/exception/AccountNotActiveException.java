package com.interswitch.corebanking.application.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when account is not active.
 * Returns: 422 ACCOUNT_NOT_ACTIVE
 */
public class AccountNotActiveException extends CbsException {

    public AccountNotActiveException(String accountId, String status) {
        super("Account is not active. Current status: " + status, HttpStatus.UNPROCESSABLE_ENTITY, "ACCOUNT_NOT_ACTIVE");
    }
}
