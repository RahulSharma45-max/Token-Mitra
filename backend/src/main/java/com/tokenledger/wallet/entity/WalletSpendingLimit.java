
package com.tokenledger.wallet.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(
    name = "wallet_spending_limits",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = "organization_id")
    }
)
public class WalletSpendingLimit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "organization_id", nullable = false, unique = true)
    private Long organizationId;

    @Column(nullable = false, precision = 20, scale = 8)
    private BigDecimal maxPerRequest = new BigDecimal("100");

    @Column(nullable = false, precision = 20, scale = 8)
    private BigDecimal dailyLimit = new BigDecimal("1000");

    @Column(nullable = false, precision = 20, scale = 8)
    private BigDecimal monthlyLimit = new BigDecimal("10000");

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    protected WalletSpendingLimit() {}

    public WalletSpendingLimit(Long organizationId) {
        this.organizationId = organizationId;
    }

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Long getOrganizationId() {
        return organizationId;
    }

    public BigDecimal getMaxPerRequest() {
        return maxPerRequest;
    }

    public BigDecimal getDailyLimit() {
        return dailyLimit;
    }

    public BigDecimal getMonthlyLimit() {
        return monthlyLimit;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setMaxPerRequest(BigDecimal maxPerRequest) {
        this.maxPerRequest = maxPerRequest;
    }

    public void setDailyLimit(BigDecimal dailyLimit) {
        this.dailyLimit = dailyLimit;
    }

    public void setMonthlyLimit(BigDecimal monthlyLimit) {
        this.monthlyLimit = monthlyLimit;
    }
}
