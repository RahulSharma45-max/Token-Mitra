
package com.tokenledger.ledger.repository;

import com.tokenledger.ledger.entity.LedgerAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LedgerAccountRepository
        extends JpaRepository<LedgerAccount, Long> {

    List<LedgerAccount> findByOrganizationId(Long organizationId);

    Optional<LedgerAccount> findByOrganizationIdAndAccountCode(
            Long organizationId,
            String accountCode
    );

    boolean existsByOrganizationIdAndAccountCode(
            Long organizationId,
            String accountCode
    );
}
