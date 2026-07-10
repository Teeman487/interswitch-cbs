package com.interswitch.corebanking.domain.repository;

import com.interswitch.corebanking.domain.entity.LedgerEntry;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * LedgerEntry repository as per LLD specification.
 */
@Repository
public interface LedgerEntryRepository extends JpaRepository<LedgerEntry, String> {

    /**
     * Find ledger entries by account ID, ordered by postedAt descending.
     * Used by: account statement generation
     */
    Page<LedgerEntry> findByAccountIdOrderByPostedAtDesc(String accountId, Pageable pageable);

    /**
     * Find ledger entries by authorization code.
     * Used by: settlement reconciliation (should return 2 entries)
     */
    List<LedgerEntry> findByAuthorizationCode(String authorizationCode);

    /**
     * Find ledger entries by settlement ID.
     * Used by: settlement batch reconciliation
     */
    List<LedgerEntry> findBySettlementId(String settlementId);

    /**
     * Check if settlement ID already exists.
     * Used by: postSettlement() — idempotency check
     */
    boolean existsBySettlementId(String settlementId);

    /**
     * Find most recent ledger entry for an account.
     * Used by: get running balance before posting new entry
     */
    Optional<LedgerEntry> findTopByAccountIdOrderByPostedAtDesc(String accountId);

    /**
     * Compute net balance change since a given time.
     * Used by: reconciliation and audit tools
     */
    @Query("SELECT COALESCE(SUM(CASE WHEN e.entryType = 'CREDIT' THEN e.amount ELSE -e.amount END), 0) " +
           "FROM LedgerEntry e WHERE e.accountId = :accountId AND e.postedAt >= :since")
    BigDecimal computeNetBalanceSince(@Param("accountId") String accountId, @Param("since") Instant since);
}
