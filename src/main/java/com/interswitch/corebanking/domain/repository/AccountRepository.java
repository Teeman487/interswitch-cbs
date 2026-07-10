package com.interswitch.corebanking.domain.repository;

import com.interswitch.corebanking.domain.entity.Account;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Account repository as per LLD specification.
 */
@Repository
public interface AccountRepository extends JpaRepository<Account, String> {

    /**
     * Find account by account number.
     * Used by: createAccount() — duplicate check
     *          getByAccountNumber() — number-based lookup
     */
    Optional<Account> findByAccountNumber(String accountNumber);

    /**
     * Check if account number exists.
     * Used by: createAccount() — fast duplicate check
     */
    boolean existsByAccountNumber(String accountNumber);

    /**
     * Find accounts by owner ID.
     * Used by: admin/reporting queries
     */
    List<Account> findByOwnerId(String ownerId);

    /**
     * Find account by ID with pessimistic write lock.
     * Used by: LedgerService.postSettlement() — safe balance update
     */
//    @Lock(LockModeType.PESSIMISTIC_WRITE)
//    Optional<Account> findById(String id);
}
