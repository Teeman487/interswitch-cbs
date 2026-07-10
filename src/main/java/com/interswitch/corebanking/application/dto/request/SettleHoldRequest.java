package com.interswitch.corebanking.application.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * SettleHoldRequest DTO as per LLD (CBS-03 request).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SettleHoldRequest {

    @NotBlank(message = "Settlement ID is required")
    private String settlementId;

    @NotNull(message = "Settlement amount is required")
    @DecimalMin(value = "0.01", message = "Settlement amount must be at least 0.01")
    private BigDecimal settlementAmount;

    @NotBlank(message = "Receiver account ID is required")
    private String receiverAccountId;
}
