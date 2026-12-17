
package com.tokenledger.ledger.repository;

import com.tokenledger.ledger.entity.LedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LedgerEntryRepository
        extends JpaRepository<LedgerEntry, Long> {

    List<LedgerEntry> findByJournalIdOrderByIdAsc(Long journalId);

    List<LedgerEntry> findByAccountIdOrderByCreatedAtDesc(Long accountId);
}
