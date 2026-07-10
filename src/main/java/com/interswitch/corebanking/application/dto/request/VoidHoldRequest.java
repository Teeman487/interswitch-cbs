package com.interswitch.corebanking.application.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

/**
 * VoidHoldRequest DTO as per LLD (CBS-04 request).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VoidHoldRequest {

    @NotBlank(message = "Reason is required")
    @Pattern(regexp = "SAGA_COMPENSATION|SETTLEMENT_FAILURE|EXPIRED|CARDHOLDER_REQUEST|DUPLICATE_HOLD",
            message = "Reason must be one of: SAGA_COMPENSATION, SETTLEMENT_FAILURE, EXPIRED, CARDHOLDER_REQUEST, DUPLICATE_HOLD")
    private String reason;

    @NotBlank(message = "Initiator is required")
    private String initiator;

    private String notes;
}
