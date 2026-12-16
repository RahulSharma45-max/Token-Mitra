
package com.tokenledger.wallet.repository;

import com.tokenledger.wallet.entity.OrganizationWallet;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface OrganizationWalletRepository
        extends JpaRepository<OrganizationWallet, Long> {

    Optional<OrganizationWallet> findByOrganizationId(Long organizationId);

    boolean existsByOrganizationId(Long organizationId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT w
        FROM OrganizationWallet w
        WHERE w.organizationId = :organizationId
    """)
    Optional<OrganizationWallet> findByOrganizationIdForUpdate(
            @Param("organizationId") Long organizationId
    );
}
