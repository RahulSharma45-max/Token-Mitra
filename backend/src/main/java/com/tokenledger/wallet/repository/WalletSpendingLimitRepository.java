
package com.tokenledger.wallet.repository;

import com.tokenledger.wallet.entity.WalletSpendingLimit;
import org.springframework.data.jpa.repository.JpaRepository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface WalletSpendingLimitRepository
        extends JpaRepository<WalletSpendingLimit, Long> {

    Optional<WalletSpendingLimit> findByOrganizationId(Long organizationId);

    boolean existsByOrganizationId(Long organizationId);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("""
    SELECT l
    FROM WalletSpendingLimit l
    WHERE l.organizationId = :organizationId
""")
Optional<WalletSpendingLimit> findByOrganizationIdForUpdate(
        @Param("organizationId") Long organizationId
);
}
