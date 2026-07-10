package com.interswitch.corebanking.domain.entity;

import com.interswitch.corebanking.domain.enums.EntryType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * LedgerEntry entity as per LLD specification.
 * Table: ledger_entries
 * Purpose: Immutable double-entry bookkeeping record.
 * Created ONLY at settlement time — never on hold/void.
 */
@Entity
@Table(name = "ledger_entries", indexes = {
        @Index(name = "idx_ledger_account_id", columnList = "account_id"),
        @Index(name = "idx_auth_code", columnList = "authorization_code"),
        @Index(name = "idx_settlement_id", columnList = "settlement_id"),
        @Index(name = "idx_entry_type", columnList = "entry_type"),
        @Index(name = "idx_posted_at", columnList = "posted_at")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LedgerEntry {

    @Id
    @Column(name = "id", length = 36)
    private String id;

    @Column(name = "account_id", nullable = false, length = 36)
    private String accountId;

    @Column(name = "authorization_code", nullable = false, length = 20)
    private String authorizationCode;

    @Column(name = "settlement_id", nullable = false, length = 36)
    private String settlementId;

    @Enumerated(EnumType.STRING)
    @Column(name = "entry_type", nullable = false, length = 10)
    private EntryType entryType;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(nullable = false, length = 255)
    private String description;

    @Column(name = "balance_after_entry", nullable = false, precision = 19, scale = 2)
    private BigDecimal balanceAfterEntry;

    @CreationTimestamp
    @Column(name = "posted_at", nullable = false, updatable = false)
    private Instant postedAt;

    @PrePersist
    public void prePersist() {
        if (this.id == null) {
            this.id = java.util.UUID.randomUUID().toString();
        }
    }
}
