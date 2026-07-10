package com.interswitch.corebanking.application.service;

import com.interswitch.corebanking.application.dto.request.PlaceHoldRequest;
import com.interswitch.corebanking.application.dto.request.SettleHoldRequest;
import com.interswitch.corebanking.application.dto.request.VoidHoldRequest;
import com.interswitch.corebanking.application.dto.response.HoldPageResponse;
import com.interswitch.corebanking.application.dto.response.HoldResponse;
import com.interswitch.corebanking.application.exception.*;
import com.interswitch.corebanking.domain.entity.Account;
import com.interswitch.corebanking.domain.entity.Hold;
import com.interswitch.corebanking.domain.entity.LedgerEntry;
import com.interswitch.corebanking.domain.enums.HoldStatus;
import com.interswitch.corebanking.domain.enums.VoidReason;
import com.interswitch.corebanking.domain.repository.AccountRepository;
import com.interswitch.corebanking.domain.repository.HoldRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

/**
 * HoldService as per LLD specification.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HoldService {

    private final HoldRepository holdRepository;
    private final AccountRepository accountRepository;
    private final AccountService accountService;
    private final LedgerService ledgerService;

    /**
     * CBS-02 — place authorization hold.
     */
    @Transactional
    public HoldResponse placeHold(String accountId, PlaceHoldRequest request) {
        log.info("Placing hold for account: {}, authCode: {}", accountId, request.getAuthorizationCode());

        // 1. existsByAuthorizationCode — throw 409 if duplicate
        if (holdRepository.existsByAuthorizationCode(request.getAuthorizationCode())) {
            throw new DuplicateAuthorizationCodeException(request.getAuthorizationCode());
        }

        // 2. validateActiveAccount
        Account account = accountService.validateActiveAccount(accountId);

        // 3. sumActiveHoldsByAccountId
        BigDecimal totalActiveHolds = holdRepository.sumActiveHoldsByAccountId(accountId);

        // 4. computeAvailableBalance
        BigDecimal availableBalance = accountService.computeAvailableBalance(
                account.getBalance(),
                account.getOverdraftLimit(),
                totalActiveHolds
        );

        // 5. check: availableBalance >= amount — throw 422 if not
        if (availableBalance.compareTo(request.getAmount()) < 0) {
            throw new InsufficientFundsException(availableBalance);
        }

        // 6. build Hold with ACTIVE status
        // 7. compute expiresAt = now + expiryMinutes
        Instant expiresAt = Instant.now().plus(request.getExpiryMinutes(), ChronoUnit.MINUTES);

        Hold hold = Hold.builder()
                .accountId(accountId)
                .authorizationCode(request.getAuthorizationCode())
                .amount(request.getAmount())
                .currency(request.getCurrency())
                .channel(request.getChannel())
                .merchantName(request.getMerchantName())
                .merchantCategoryCode(request.getMerchantCategoryCode())
                .terminalId(request.getTerminalId())
                .status(HoldStatus.ACTIVE)
                .expiresAt(expiresAt)
                .build();

        // 8. save and return HoldResponse
        Hold saved = holdRepository.save(hold);
        return mapToResponse(saved, false);
    }

    /**
     * CBS-03 — convert hold to posted debit.
     */
    @Transactional
    public HoldResponse settleHold(String holdId, SettleHoldRequest request) {
        log.info("Settling hold: {}, settlementId: {}", holdId, request.getSettlementId());

        // 1. existsBySettlementId — throw 409 if duplicate
        ledgerService.validateSettlementIdUnique(request.getSettlementId());

        // 2. findById hold — throw 404 if not found
        Hold hold = holdRepository.findById(holdId)
                .orElseThrow(() -> new HoldNotFoundException(holdId));

        // 3. check status — throw 409/422 if not ACTIVE
        if (hold.getStatus() == HoldStatus.SETTLED) {
            throw new HoldAlreadySettledException(holdId);
        }
        if (hold.getStatus() == HoldStatus.VOIDED) {
            throw new HoldVoidedException(holdId);
        }
        if (hold.getStatus() == HoldStatus.EXPIRED) {
            throw new HoldExpiredException(holdId);
        }

        // 4. check settlementAmount <= hold.amount — throw 422 if not
        if (request.getSettlementAmount().compareTo(hold.getAmount()) > 0) {
            throw new SettlementAmountExceedsHoldException(holdId);
        }

        // 5. findByIdWithLock(senderAccountId)
        Account senderAccount = accountRepository.findById(hold.getAccountId())
                .orElseThrow(() -> new AccountNotFoundException(hold.getAccountId()));

        // 6. compute newSenderBalance
        BigDecimal newSenderBalance = senderAccount.getBalance().subtract(request.getSettlementAmount());

        // 7. write DEBIT LedgerEntry for sender
        LedgerEntry debitEntry = ledgerService.postDebitEntry(
                senderAccount.getId(),
                hold.getAuthorizationCode(),
                request.getSettlementId(),
                request.getSettlementAmount(),
                hold.getCurrency(),
                "Settlement: " + hold.getMerchantName(),
                newSenderBalance
        );

        // 8. findByIdWithLock(receiverAccountId)
        Account receiverAccount = accountRepository.findById(request.getReceiverAccountId())
                .orElseThrow(() -> new AccountNotFoundException(request.getReceiverAccountId()));

        // 9. compute newReceiverBalance
        BigDecimal newReceiverBalance = receiverAccount.getBalance().add(request.getSettlementAmount());

        // 10. write CREDIT LedgerEntry for receiver
        LedgerEntry creditEntry = ledgerService.postCreditEntry(
                receiverAccount.getId(),
                hold.getAuthorizationCode(),
                request.getSettlementId(),
                request.getSettlementAmount(),
                hold.getCurrency(),
                "Settlement from: " + senderAccount.getAccountNumber(),
                newReceiverBalance
        );

        // 11. update sender account.balance
        senderAccount.setBalance(newSenderBalance);
        accountRepository.save(senderAccount);

        // 12. update receiver account.balance
        receiverAccount.setBalance(newReceiverBalance);
        accountRepository.save(receiverAccount);

        // 13. update hold: SETTLED, settledAmount, debitEntryId, creditEntryId
        BigDecimal settledAmount = request.getSettlementAmount();
        BigDecimal voidedAmount = hold.getAmount().subtract(settledAmount);

        hold.setStatus(HoldStatus.SETTLED);
        hold.setSettledAmount(settledAmount);
        hold.setVoidedAmount(voidedAmount);
        hold.setSettlementId(request.getSettlementId());
        hold.setDebitEntryId(debitEntry.getId());
        hold.setCreditEntryId(creditEntry.getId());
        hold.setSettledAt(Instant.now());

        Hold saved = holdRepository.save(hold);

        // 14. return HoldResponse
        return mapToResponse(saved, false);
    }

    /**
     * CBS-04 — release hold (Saga compensation).
     * Idempotent — VOIDED/EXPIRED hold returns existing record.
     */
    @Transactional
    public HoldResponse voidHold(String holdId, VoidHoldRequest request) {
        log.info("Voiding hold: {}, reason: {}", holdId, request.getReason());

        // 1. findById hold — throw 404 if not found
        Hold hold = holdRepository.findById(holdId)
                .orElseThrow(() -> new HoldNotFoundException(holdId));

        // 2. if VOIDED or EXPIRED: return with idempotent=true
        if (hold.getStatus() == HoldStatus.VOIDED || hold.getStatus() == HoldStatus.EXPIRED) {
            return mapToResponse(hold, true);
        }

        // 3. if SETTLED: throw 422 HOLD_ALREADY_SETTLED
        if (hold.getStatus() == HoldStatus.SETTLED) {
            throw new HoldAlreadySettledException(holdId);
        }

        // 4. update hold: VOIDED, voidedAt, voidReason
        hold.setStatus(HoldStatus.VOIDED);
        hold.setVoidedAt(Instant.now());
        hold.setVoidReason(VoidReason.valueOf(request.getReason()));
        hold.setVoidedAmount(hold.getAmount());

        Hold saved = holdRepository.save(hold);

        // 5. save and return HoldResponse with idempotent=false
        return mapToResponse(saved, false);
    }

    /**
     * CBS-05 — paginated holds for account.
     */
    public HoldPageResponse listHolds(String accountId, HoldStatus status, int page, int size) {
        log.info("Listing holds for account: {}, status: {}, page: {}, size: {}", accountId, status, page, size);

        // 1. build Pageable(page, min(size,100), sort by createdAt DESC)
        int safeSize = Math.min(size, 100);
        Pageable pageable = PageRequest.of(page, safeSize, Sort.by(Sort.Direction.DESC, "createdAt"));

        // 2. if status != null: findByAccountIdAndStatus else: findByAccountId
        Page<Hold> holdPage;
        if (status != null) {
            holdPage = holdRepository.findByAccountIdAndStatus(accountId, status, pageable);
        } else {
            holdPage = holdRepository.findByAccountId(accountId, pageable);
        }

        // 3. sumActiveHoldsByAccountId
        BigDecimal totalActiveHolds = holdRepository.sumActiveHoldsByAccountId(accountId);

        // 4. countByAccountIdAndStatus(ACTIVE)
        long activeHoldCount = holdRepository.countByAccountIdAndStatus(accountId, HoldStatus.ACTIVE);

        // 5. map holds to HoldResponse list
        List<HoldResponse> holds = holdPage.getContent().stream()
                .map(hold -> mapToResponse(hold, false))
                .collect(Collectors.toList());

        // 6. build and return HoldPageResponse
        return HoldPageResponse.builder()
                .accountId(accountId)
                .totalActiveHolds(totalActiveHolds)
                .activeHoldCount(activeHoldCount)
                .holds(holds)
                .page(holdPage.getNumber())
                .size(holdPage.getSize())
                .totalElements(holdPage.getTotalElements())
                .totalPages(holdPage.getTotalPages())
                .last(holdPage.isLast())
                .build();
    }

    /**
     * Scheduled task to expire stale holds.
     * Runs every 5 minutes (300,000 ms).
     */
    @Scheduled(fixedDelay = 300_000)
    @Transactional
    public void expireStaleHolds() {
        log.info("Running scheduled task: expireStaleHolds");

        Instant now = Instant.now();
        List<Hold> expiredHolds = holdRepository.findExpiredActiveHolds(now);

        for (Hold hold : expiredHolds) {
            log.info("Expiring hold: {}, authCode: {}", hold.getId(), hold.getAuthorizationCode());
            hold.setStatus(HoldStatus.EXPIRED);
            hold.setVoidedAt(now);
            hold.setVoidReason(VoidReason.EXPIRED);
            hold.setVoidedAmount(hold.getAmount());
            holdRepository.save(hold);
        }

        log.info("Expired {} holds", expiredHolds.size());
    }

    /**
     * Maps Hold entity to HoldResponse DTO.
     */
    private HoldResponse mapToResponse(Hold hold, boolean idempotent) {
        return HoldResponse.builder()
                .holdId(hold.getId())
                .accountId(hold.getAccountId())
                .authorizationCode(hold.getAuthorizationCode())
                .amount(hold.getAmount())
                .settledAmount(hold.getSettledAmount())
                .voidedAmount(hold.getVoidedAmount())
                .currency(hold.getCurrency())
                .channel(hold.getChannel())
                .merchantName(hold.getMerchantName())
                .merchantCategoryCode(hold.getMerchantCategoryCode())
                .terminalId(hold.getTerminalId())
                .status(hold.getStatus().name())
                .idempotent(idempotent)
                .settlementId(hold.getSettlementId())
                .debitEntryId(hold.getDebitEntryId())
                .creditEntryId(hold.getCreditEntryId())
                .expiresAt(hold.getExpiresAt())
                .settledAt(hold.getSettledAt())
                .voidedAt(hold.getVoidedAt())
                .voidReason(hold.getVoidReason() != null ? hold.getVoidReason().name() : null)
                .createdAt(hold.getCreatedAt())
                .build();
    }
}
