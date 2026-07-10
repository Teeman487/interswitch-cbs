package com.interswitch.corebanking.application.service;

import com.interswitch.corebanking.application.dto.request.CreateAccountRequest;
import com.interswitch.corebanking.application.dto.response.AccountResponse;
import com.interswitch.corebanking.application.exception.AccountNotActiveException;
import com.interswitch.corebanking.application.exception.AccountNotFoundException;
import com.interswitch.corebanking.application.exception.DuplicateAccountNumberException;
import com.interswitch.corebanking.domain.entity.Account;
import com.interswitch.corebanking.domain.enums.AccountStatus;
import com.interswitch.corebanking.domain.enums.HoldStatus;
import com.interswitch.corebanking.domain.repository.AccountRepository;
import com.interswitch.corebanking.domain.repository.HoldRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * AccountService as per LLD specification.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AccountService {

    private final AccountRepository accountRepository;
    private final HoldRepository holdRepository;

    /**
     * CBS-01 — balance enquiry with live hold totals.
     */
    public AccountResponse getBalance(String accountId) {
        log.info("Getting balance for account: {}", accountId);

        // 1. findById or throw AccountNotFoundException
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));

        // 2. sumActiveHoldsByAccountId
        BigDecimal totalActiveHolds = holdRepository.sumActiveHoldsByAccountId(accountId);

        // 3. countByAccountIdAndStatus(ACTIVE)
        long holdCount = holdRepository.countByAccountIdAndStatus(accountId, HoldStatus.ACTIVE);

        // 4. computeAvailableBalance
        BigDecimal availableBalance = computeAvailableBalance(
                account.getBalance(),
                account.getOverdraftLimit(),
                totalActiveHolds
        );

        // 5. build and return AccountResponse
        return AccountResponse.builder()
                .accountId(account.getId())
                .accountNumber(account.getAccountNumber())
                .ownerId(account.getOwnerId())
                .currency(account.getCurrency())
                .ledgerBalance(account.getBalance())
                .overdraftLimit(account.getOverdraftLimit())
                .totalActiveHolds(totalActiveHolds)
                .availableBalance(availableBalance)
                .status(account.getStatus().name())
                .holdCount(holdCount)
                .createdAt(account.getCreatedAt())
                .timestamp(Instant.now())
                .build();
    }

    /**
     * CBS-06 — create new account in ACTIVE status.
     */
    @Transactional
    public AccountResponse createAccount(CreateAccountRequest request) {
        log.info("Creating account with number: {}", request.getAccountNumber());

        // 1. existsByAccountNumber — throw 409 if duplicate
        if (accountRepository.existsByAccountNumber(request.getAccountNumber())) {
            throw new DuplicateAccountNumberException(request.getAccountNumber());
        }

        // 2. build Account with zero balance
        Account account = Account.builder()
                .ownerId(request.getOwnerId())
                .accountNumber(request.getAccountNumber())
                .currency(request.getCurrency())
                .balance(BigDecimal.ZERO)
                .overdraftLimit(request.getOverdraftLimit())
                .status(AccountStatus.ACTIVE)
                .build();

        // 3. save and return AccountResponse
        Account saved = accountRepository.save(account);

        return AccountResponse.builder()
                .accountId(saved.getId())
                .accountNumber(saved.getAccountNumber())
                .ownerId(saved.getOwnerId())
                .currency(saved.getCurrency())
                .ledgerBalance(saved.getBalance())
                .overdraftLimit(saved.getOverdraftLimit())
                .totalActiveHolds(BigDecimal.ZERO)
                .availableBalance(saved.getOverdraftLimit()) // balance(0) + overdraftLimit - holds(0)
                .status(saved.getStatus().name())
                .holdCount(0L)
                .createdAt(saved.getCreatedAt())
                .timestamp(Instant.now())
                .build();
    }

    /**
     * Computes available balance.
     * Formula: balance + overdraftLimit - totalActiveHolds
     */
    public BigDecimal computeAvailableBalance(BigDecimal balance, BigDecimal overdraftLimit, BigDecimal totalActiveHolds) {
        return balance.add(overdraftLimit).subtract(totalActiveHolds);
    }

    /**
     * Shared validation used by HoldService before placeHold.
     * Throws AccountNotFoundException or AccountNotActiveException.
     */
    public Account validateActiveAccount(String accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));

        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new AccountNotActiveException(accountId, account.getStatus().name());
        }

        return account;
    }

    /**
     * Find account by account number.
     */
    public Account findByAccountNumber(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));
    }
}
