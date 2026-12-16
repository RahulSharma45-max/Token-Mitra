
package com.tokenledger.wallet.repository;

import com.tokenledger.wallet.entity.WalletReservation;
import com.tokenledger.wallet.entity.WalletReservation.ReservationStatus;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

public interface WalletReservationRepository
        extends JpaRepository<WalletReservation, Long> {

    Optional<WalletReservation> findByReferenceId(String referenceId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT r
        FROM WalletReservation r
        WHERE r.referenceId = :referenceId
    """)
    Optional<WalletReservation> findByReferenceIdForUpdate(
            @Param("referenceId") String referenceId
    );

    @Query("""
    SELECT COALESCE(SUM(r.reservedAmount), 0)
    FROM WalletReservation r
    WHERE r.organizationId = :organizationId
      AND r.status = :status
""")
BigDecimal sumActiveReservations(
        @Param("organizationId") Long organizationId,
        @Param("status") ReservationStatus status
);
}
