package com.interswitch.corebanking.adapter.controller;

import com.interswitch.corebanking.application.dto.request.CreateAccountRequest;
import com.interswitch.corebanking.application.dto.response.AccountResponse;
import com.interswitch.corebanking.application.dto.response.HoldPageResponse;
import com.interswitch.corebanking.application.service.AccountService;
import com.interswitch.corebanking.application.service.HoldService;
import com.interswitch.corebanking.domain.enums.HoldStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/**
 * AccountController as per LLD specification.
 * Base path: /api/v1/accounts
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;
    private final HoldService holdService;

    /**
     * CBS-06: Create an account
     * POST /api/v1/accounts
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AccountResponse createAccount(
            @Valid @RequestBody CreateAccountRequest request,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        log.info("POST /api/v1/accounts - Creating account: {}", request.getAccountNumber());
        return accountService.createAccount(request);
    }

    /**
     * CBS-01: Get account balance and available funds
     * GET /api/v1/accounts/{accountId}/balance
     */
    @GetMapping("/{accountId}/balance")
    public AccountResponse getBalance(
            @PathVariable String accountId,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        log.info("GET /api/v1/accounts/{}/balance - Getting balance", accountId);
        return accountService.getBalance(accountId);
    }

    /**
     * CBS-05: Get active holds for an account
     * GET /api/v1/accounts/{accountId}/holds
     */
    @GetMapping("/{accountId}/holds")
    public HoldPageResponse listHolds(
            @PathVariable String accountId,
            @RequestParam(required = false) HoldStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        log.info("GET /api/v1/accounts/{}/holds - Listing holds, status: {}, page: {}, size: {}", accountId, status, page, size);
        return holdService.listHolds(accountId, status, page, size);
    }
}
