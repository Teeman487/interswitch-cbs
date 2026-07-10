package com.interswitch.corebanking.application.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when authorization code already exists.
 * Returns: 409 DUPLICATE_AUTHORIZATION_CODE
 */
public class DuplicateAuthorizationCodeException extends CbsException {

    public DuplicateAuthorizationCodeException(String authorizationCode) {
        super("Authorization code already exists: " + authorizationCode, HttpStatus.CONFLICT, "DUPLICATE_AUTHORIZATION_CODE");
    }
}
