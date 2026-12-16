
package com.tokenledger.wallet.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "wallet_transactions")
public class WalletTransaction {

    public enum TransactionType {
        CREDIT,
        DEBIT,
        RESERVATION,
        REFUND
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long organizationId;

    @Column(nullable = false)
    private Long walletId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TransactionType type;

    @Column(nullable = false, precision = 20, scale = 8)
    private BigDecimal amount;

    @Column(length = 255)
    private String description;

    @Column(unique = true, length = 100)
    private String referenceId;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    protected WalletTransaction() {}

    public WalletTransaction(
            Long organizationId,
            Long walletId,
            TransactionType type,
            BigDecimal amount,
            String description,
            String referenceId
    ) {
        this.organizationId = organizationId;
        this.walletId = walletId;
        this.type = type;
        this.amount = amount;
        this.description = description;
        this.referenceId = referenceId;
    }

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Long getOrganizationId() {
        return organizationId;
    }

    public Long getWalletId() {
        return walletId;
    }

    public TransactionType getType() {
        return type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getDescription() {
        return description;
    }

    public String getReferenceId() {
        return referenceId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
