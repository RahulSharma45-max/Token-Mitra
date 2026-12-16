
package com.tokenledger.wallet.repository;

import com.tokenledger.wallet.entity.WalletTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WalletTransactionRepository
        extends JpaRepository<WalletTransaction, Long> {

    List<WalletTransaction> findByOrganizationIdOrderByCreatedAtDesc(
            Long organizationId
    );

    List<WalletTransaction> findByWalletIdOrderByCreatedAtDesc(
            Long walletId
    );

    boolean existsByReferenceId(String referenceId);
}
