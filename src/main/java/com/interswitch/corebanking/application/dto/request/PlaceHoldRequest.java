package com.interswitch.corebanking.application.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * PlaceHoldRequest DTO as per LLD (CBS-02 request).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlaceHoldRequest {

    @NotBlank(message = "Authorization code is required")
    @Size(max = 20, message = "Authorization code must not exceed 20 characters")
    private String authorizationCode;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be at least 0.01")
    private BigDecimal amount;

    @NotBlank(message = "Currency is required")
    @Pattern(regexp = "NGN|USD|GBP|EUR", message = "Currency must be one of: NGN, USD, GBP, EUR")
    private String currency;

    @NotBlank(message = "Channel is required")
    @Pattern(regexp = "ATM|POS|ONLINE|MOBILE|USSD", message = "Channel must be one of: ATM, POS, ONLINE, MOBILE, USSD")
    private String channel;

    @Size(max = 40, message = "Merchant name must not exceed 40 characters")
    private String merchantName;

    @Pattern(regexp = "\\d{4}|$", message = "Merchant category code must be exactly 4 digits")
    private String merchantCategoryCode;

    @Size(max = 8, message = "Terminal ID must not exceed 8 characters")
    private String terminalId;

    @NotNull(message = "Expiry minutes is required")
    private Integer expiryMinutes;
}
