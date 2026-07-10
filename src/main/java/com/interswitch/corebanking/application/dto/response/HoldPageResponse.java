package com.interswitch.corebanking.application.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * HoldPageResponse DTO as per LLD (CBS-05 response wrapper).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HoldPageResponse {

    private String accountId;
    private BigDecimal totalActiveHolds;
    private Long activeHoldCount;
    private List<HoldResponse> holds;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
    private boolean last;
}
