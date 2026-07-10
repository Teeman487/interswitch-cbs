package com.interswitch.corebanking.adapter.controller;

import com.interswitch.corebanking.application.dto.request.PlaceHoldRequest;
import com.interswitch.corebanking.application.dto.request.SettleHoldRequest;
import com.interswitch.corebanking.application.dto.request.VoidHoldRequest;
import com.interswitch.corebanking.application.dto.response.HoldResponse;
import com.interswitch.corebanking.application.service.HoldService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/**
 * HoldController as per LLD specification.
 * Base path: /api/v1/accounts
 */
@Slf4j
@RestController
@RequiredArgsConstructor
public class HoldController {

    private final HoldService holdService;

    /**
     * CBS-02: Place a hold on an account
     * POST /api/v1/accounts/{accountId}/holds
     */
    @PostMapping("/api/v1/accounts/{accountId}/holds")
    @ResponseStatus(HttpStatus.CREATED)
    public HoldResponse placeHold(
            @PathVariable String accountId,
            @Valid @RequestBody PlaceHoldRequest request,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        log.info("POST /api/v1/accounts/{}/holds - Placing hold, authCode: {}", accountId, request.getAuthorizationCode());
        return holdService.placeHold(accountId, request);
    }

    /**
     * CBS-03: Settle a hold
     * POST /api/v1/accounts/holds/{holdId}/settle
     */
    @PostMapping("/api/v1/accounts/holds/{holdId}/settle")
    public HoldResponse settleHold(
            @PathVariable String holdId,
            @Valid @RequestBody SettleHoldRequest request,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        log.info("POST /api/v1/accounts/holds/{}/settle - Settling hold, settlementId: {}", holdId, request.getSettlementId());
        return holdService.settleHold(holdId, request);
    }

    /**
     * CBS-04: Void a hold
     * POST /api/v1/accounts/holds/{holdId}/void
     */
    @PostMapping("/api/v1/accounts/holds/{holdId}/void")
    public HoldResponse voidHold(
            @PathVariable String holdId,
            @Valid @RequestBody VoidHoldRequest request,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        log.info("POST /api/v1/accounts/holds/{}/void - Voiding hold, reason: {}", holdId, request.getReason());
        return holdService.voidHold(holdId, request);
    }
}
