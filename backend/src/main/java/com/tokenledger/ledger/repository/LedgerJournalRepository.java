
package com.tokenledger.ledger.repository;

import com.tokenledger.ledger.entity.LedgerJournal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LedgerJournalRepository
        extends JpaRepository<LedgerJournal, Long> {

    List<LedgerJournal> findByOrganizationIdOrderByCreatedAtDesc(
            Long organizationId
    );

    Optional<LedgerJournal> findByOrganizationIdAndReferenceId(
            Long organizationId,
            String referenceId
    );

    boolean existsByOrganizationIdAndReferenceId(
            Long organizationId,
            String referenceId
    );
}
