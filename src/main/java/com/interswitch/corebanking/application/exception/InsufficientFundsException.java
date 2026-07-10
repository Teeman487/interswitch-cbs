package com.interswitch.corebanking.application.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;

/**
 * Exception thrown when account has insufficient funds.
 * Returns: 422 INSUFFICIENT_FUNDS
 */
@Getter
public class InsufficientFundsException extends CbsException {

    private final BigDecimal availableBalance;

    public InsufficientFundsException(BigDecimal availableBalance) {
        super("Insufficient funds. Available balance: " + availableBalance, HttpStatus.UNPROCESSABLE_ENTITY, "INSUFFICIENT_FUNDS");
        this.availableBalance = availableBalance;
    }
}
