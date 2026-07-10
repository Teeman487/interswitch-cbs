package com.interswitch.corebanking.application.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * AccountResponse DTO as per LLD (CBS-01 and CBS-06 response).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountResponse {

    private String accountId;
    private String accountNumber;
    private String ownerId;
    private String currency;
    private BigDecimal ledgerBalance;
    private BigDecimal overdraftLimit;
    private BigDecimal totalActiveHolds;
    private BigDecimal availableBalance;
    private String status;
    private Long holdCount;
    private Instant createdAt;
    private Instant timestamp;
}
