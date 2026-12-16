
package com.tokenledger.wallet.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(
        name = "wallet_reservations",
        indexes = {
                @Index(
                        name = "idx_reservation_org_status",
                        columnList = "organization_id, status"
                ),
                @Index(
                        name = "idx_reservation_created_at",
                        columnList = "created_at"
                )
        }
)
public class WalletReservation {

    public enum ReservationStatus {
        ACTIVE,
        SETTLED,
        RELEASED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long organizationId;

    @Column(nullable = false)
    private Long walletId;

    @Column(nullable = false, unique = true, length = 100)
    private String referenceId;

    @Column(nullable = false, precision = 20, scale = 8)
    private BigDecimal reservedAmount;

    @Column(precision = 20, scale = 8)
    private BigDecimal actualAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReservationStatus status;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    private Instant settledAt;

    protected WalletReservation() {
    }

    public WalletReservation(
            Long organizationId,
            Long walletId,
            String referenceId,
            BigDecimal reservedAmount
    ) {
        this.organizationId = organizationId;
        this.walletId = walletId;
        this.referenceId = referenceId;
        this.reservedAmount = reservedAmount;
        this.status = ReservationStatus.ACTIVE;
    }

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }

    public void settle(BigDecimal actualAmount) {
        if (status != ReservationStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Only active reservations can be settled"
            );
        }

        if (actualAmount == null
                || actualAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Actual amount cannot be negative or null"
            );
        }

        this.actualAmount = actualAmount;
        this.status = ReservationStatus.SETTLED;
        this.settledAt = Instant.now();
    }

    public void release() {
        if (status != ReservationStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Only active reservations can be released"
            );
        }

        this.status = ReservationStatus.RELEASED;
        this.settledAt = Instant.now();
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

    public String getReferenceId() {
        return referenceId;
    }

    public BigDecimal getReservedAmount() {
        return reservedAmount;
    }

    public BigDecimal getActualAmount() {
        return actualAmount;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getSettledAt() {
        return settledAt;
    }
}
