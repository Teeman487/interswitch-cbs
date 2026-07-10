package com.interswitch.corebanking.application.service;

import com.interswitch.corebanking.application.exception.DuplicateSettlementIdException;
import com.interswitch.corebanking.domain.entity.LedgerEntry;
import com.interswitch.corebanking.domain.enums.EntryType;
import com.interswitch.corebanking.domain.repository.LedgerEntryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * LedgerService as per LLD specification.
 * This service is INTERNAL ONLY — no controller exposes it.
 * HoldService calls it during settlement operations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LedgerService {

    private final LedgerEntryRepository ledgerEntryRepository;

    /**
     * Creates and saves a DEBIT ledger entry.
     * Called by HoldService.settleHold() step 7.
     */
    @Transactional
    public LedgerEntry postDebitEntry(String accountId, String authorizationCode, String settlementId,
                                      BigDecimal amount, String currency, String description, BigDecimal newBalance) {
        log.info("Posting debit entry for account: {}, amount: {}", accountId, amount);

        LedgerEntry entry = LedgerEntry.builder()
                .accountId(accountId)
                .authorizationCode(authorizationCode)
                .settlementId(settlementId)
                .entryType(EntryType.DEBIT)
                .amount(amount)
                .currency(currency)
                .description(description)
                .balanceAfterEntry(newBalance)
                .build();

        return ledgerEntryRepository.save(entry);
    }

    /**
     * Creates and saves a CREDIT ledger entry.
     * Called by HoldService.settleHold() step 10.
     */
    @Transactional
    public LedgerEntry postCreditEntry(String accountId, String authorizationCode, String settlementId,
                                       BigDecimal amount, String currency, String description, BigDecimal newBalance) {
        log.info("Posting credit entry for account: {}, amount: {}", accountId, amount);

        LedgerEntry entry = LedgerEntry.builder()
                .accountId(accountId)
                .authorizationCode(authorizationCode)
                .settlementId(settlementId)
                .entryType(EntryType.CREDIT)
                .amount(amount)
                .currency(currency)
                .description(description)
                .balanceAfterEntry(newBalance)
                .build();

        return ledgerEntryRepository.save(entry);
    }

    /**
     * Returns paginated statement entries.
     */
    @Transactional(readOnly = true)
    public Page<LedgerEntry> getEntriesForAccount(String accountId, Pageable pageable) {
        return ledgerEntryRepository.findByAccountIdOrderByPostedAtDesc(accountId, pageable);
    }

    /**
     * Returns the DEBIT + CREDIT pair for one authorization.
     */
    @Transactional(readOnly = true)
    public java.util.List<LedgerEntry> getEntriesForAuthorization(String authorizationCode) {
        return ledgerEntryRepository.findByAuthorizationCode(authorizationCode);
    }

    /**
     * Checks if settlement has already been posted.
     */
    @Transactional(readOnly = true)
    public boolean isSettlementAlreadyPosted(String settlementId) {
        return ledgerEntryRepository.existsBySettlementId(settlementId);
    }

    /**
     * Validates that settlement ID is unique before processing.
     */
    @Transactional(readOnly = true)
    public void validateSettlementIdUnique(String settlementId) {
        if (ledgerEntryRepository.existsBySettlementId(settlementId)) {
            throw new DuplicateSettlementIdException(settlementId);
        }
    }
}
