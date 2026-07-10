package com.interswitch.corebanking.domain.repository;

import com.interswitch.corebanking.domain.entity.Hold;
import com.interswitch.corebanking.domain.enums.HoldStatus;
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
 * Hold repository as per LLD specification.
 */
@Repository
public interface HoldRepository extends JpaRepository<Hold, String> {

    /**
     * Find hold by authorization code.
     * Used by: placeHold() — idempotency check
     *          settle(), voidHold() — lookup before operation
     */
    Optional<Hold> findByAuthorizationCode(String authorizationCode);

    /**
     * Check if authorization code exists.
     * Used by: placeHold() — fast idempotency pre-check
     */
    boolean existsByAuthorizationCode(String authorizationCode);

    /**
     * Find holds by account ID and status (paginated).
     * Used by: CBS-05 listHolds() — filtered by status
     */
    Page<Hold> findByAccountIdAndStatus(String accountId, HoldStatus status, Pageable pageable);

    /**
     * Find holds by account ID (paginated).
     * Used by: CBS-05 listHolds() — all statuses
     */
    Page<Hold> findByAccountId(String accountId, Pageable pageable);

    /**
     * Sum all active holds for an account.
     * Used by: computeAvailableBalance() — live balance calc
     */
    @Query("SELECT COALESCE(SUM(h.amount), 0) FROM Hold h WHERE h.accountId = :accountId AND h.status = 'ACTIVE'")
    BigDecimal sumActiveHoldsByAccountId(@Param("accountId") String accountId);

    /**
     * Count holds by account ID and status.
     * Used by: CBS-01 balance response holdCount field
     */
    long countByAccountIdAndStatus(String accountId, HoldStatus status);

    /**
     * Find expired active holds.
     * Used by: HoldExpiryScheduler — sweep expired holds
     */
    @Query("SELECT h FROM Hold h WHERE h.status = 'ACTIVE' AND h.expiresAt < :now")
    List<Hold> findExpiredActiveHolds(@Param("now") Instant now);
}
