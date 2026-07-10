package com.interswitch.corebanking.application.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * CreateAccountRequest DTO as per LLD (CBS-06 request).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateAccountRequest {

    @NotBlank(message = "Owner ID is required")
    private String ownerId;

    @NotBlank(message = "Account number is required")
    @Pattern(regexp = "\\d{10}", message = "Account number must be exactly 10 digits")
    private String accountNumber;

    @NotBlank(message = "Currency is required")
    @Pattern(regexp = "NGN|USD|GBP|EUR", message = "Currency must be one of: NGN, USD, GBP, EUR")
    private String currency;

    @NotNull(message = "Overdraft limit is required")
    @DecimalMin(value = "0.00", message = "Overdraft limit cannot be negative")
    private BigDecimal overdraftLimit;
}
