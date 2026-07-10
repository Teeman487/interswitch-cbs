package com.interswitch.corebanking.application.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Base exception class for CBS as per LLD.
 */
@Getter
public class CbsException extends RuntimeException {

    private final HttpStatus status;
    private final String code;

    public CbsException(String message, HttpStatus status, String code) {
        super(message);
        this.status = status;
        this.code = code;
    }

    public CbsException(String message, Throwable cause, HttpStatus status, String code) {
        super(message, cause);
        this.status = status;
        this.code = code;
    }
}
