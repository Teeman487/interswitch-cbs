package com.interswitch.corebanking.domain.entity;

import com.interswitch.corebanking.domain.enums.HoldStatus;
import com.interswitch.corebanking.domain.enums.VoidReason;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Hold entity as per LLD specification.
 * Table: holds
 * Purpose: Represents an authorization hold (fund reservation).
 */
@Entity
@Table(name = "holds", indexes = {
        @Index(name = "idx_auth_code", columnList = "authorization_code", unique = true),
        @Index(name = "idx_account_id", columnList = "account_id"),
        @Index(name = "idx_status", columnList = "status"),
        @Index(name = "idx_expires_at", columnList = "expires_at")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Hold {

    @Id
    @Column(name = "id", length = 36)
    private String id;

    @Column(name = "account_id", nullable = false, length = 36)
    private String accountId;

    @Column(name = "authorization_code", nullable = false, unique = true, length = 20)
    private String authorizationCode;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(name = "settled_amount", precision = 19, scale = 2)
    private BigDecimal settledAmount;

    @Column(name = "voided_amount", precision = 19, scale = 2)
    private BigDecimal voidedAmount;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(nullable = false, length = 10)
    private String channel;

    @Column(name = "merchant_name", length = 40)
    private String merchantName;

    @Column(name = "merchant_category_code", length = 4)
    private String merchantCategoryCode;

    @Column(name = "terminal_id", length = 8)
    private String terminalId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    @Builder.Default
    private HoldStatus status = HoldStatus.ACTIVE;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "settled_at")
    private Instant settledAt;

    @Column(name = "voided_at")
    private Instant voidedAt;

    @Column(name = "void_reason", length = 50)
    @Enumerated(EnumType.STRING)
    private VoidReason voidReason;

    @Column(name = "settlement_id", length = 36)
    private String settlementId;

    @Column(name = "debit_entry_id", length = 36)
    private String debitEntryId;

    @Column(name = "credit_entry_id", length = 36)
    private String creditEntryId;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    public void prePersist() {
        if (this.id == null) {
            this.id = java.util.UUID.randomUUID().toString();
        }
        if (this.status == null) {
            this.status = HoldStatus.ACTIVE;
        }
    }
}
