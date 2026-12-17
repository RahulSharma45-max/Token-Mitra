
package com.tokenledger.ledger.service;

import com.tokenledger.ledger.dto.LedgerEntryRequest;
import com.tokenledger.ledger.dto.LedgerJournalRequest;
import com.tokenledger.ledger.entity.LedgerAccount;
import com.tokenledger.ledger.entity.LedgerEntry;
import com.tokenledger.ledger.entity.LedgerJournal;
import com.tokenledger.ledger.repository.LedgerAccountRepository;
import com.tokenledger.ledger.repository.LedgerEntryRepository;
import com.tokenledger.ledger.repository.LedgerJournalRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import com.tokenledger.ledger.dto.LedgerEntryResponse;
import com.tokenledger.ledger.dto.LedgerJournalResponse;
import java.util.List;

@Service
public class LedgerJournalService {

    private final LedgerJournalRepository journalRepository;
    private final LedgerAccountRepository accountRepository;
    private final LedgerEntryRepository entryRepository;

    public LedgerJournalService(
            LedgerJournalRepository journalRepository,
            LedgerAccountRepository accountRepository,
            LedgerEntryRepository entryRepository
    ) {
        this.journalRepository = journalRepository;
        this.accountRepository = accountRepository;
        this.entryRepository = entryRepository;
    }

    @Transactional
    public LedgerJournal createJournal(
            Long organizationId,
            LedgerJournalRequest request
    ) {
        if (journalRepository.existsByOrganizationIdAndReferenceId(
                organizationId, request.referenceId())) {
            throw new IllegalArgumentException(
                    "Journal reference already exists"
            );
        }

        BigDecimal totalDebits = BigDecimal.ZERO;
        BigDecimal totalCredits = BigDecimal.ZERO;

        for (LedgerEntryRequest entry : request.entries()) {
            if (entry.amount() == null ||
                    entry.amount().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException(
                        "Entry amount must be greater than zero"
                );
            }

            if (entry.entryType() == LedgerEntry.EntryType.DEBIT) {
                totalDebits = totalDebits.add(entry.amount());
            } else {
                totalCredits = totalCredits.add(entry.amount());
            }
        }

        if (totalDebits.compareTo(totalCredits) != 0) {
            throw new IllegalArgumentException(
                    "Journal is not balanced. Total debits must equal total credits."
            );
        }

        LedgerJournal journal = new LedgerJournal(
                organizationId,
                request.referenceId(),
                request.description()
        );

        journal = journalRepository.save(journal);

        for (LedgerEntryRequest entryRequest : request.entries()) {

            LedgerAccount account = accountRepository
                    .findById(entryRequest.accountId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Ledger account not found: " + entryRequest.accountId()
                    ));

            if (!account.getOrganizationId().equals(organizationId)) {
                throw new IllegalArgumentException(
                        "Ledger account does not belong to this organization"
                );
            }

            if (!account.isActive()) {
                throw new IllegalArgumentException(
                        "Ledger account is inactive"
                );
            }

            LedgerEntry entry = new LedgerEntry(
                    journal,
                    account,
                    entryRequest.entryType(),
                    entryRequest.amount(),
                    entryRequest.description()
            );

            entryRepository.save(entry);
        }

        return journal;
    }
    @Transactional(readOnly = true)
public LedgerJournalResponse getJournal(
        Long organizationId,
        String referenceId
) {
    LedgerJournal journal = journalRepository
            .findByOrganizationIdAndReferenceId(organizationId, referenceId)
            .orElseThrow(() -> new IllegalArgumentException(
                    "Journal not found"
            ));

    List<LedgerEntryResponse> entries = entryRepository
            .findByJournalIdOrderByIdAsc(journal.getId())
            .stream()
            .map(entry -> new LedgerEntryResponse(
                    entry.getId(),
                    entry.getAccount().getId(),
                    entry.getAccount().getAccountCode(),
                    entry.getAccount().getName(),
                    entry.getEntryType(),
                    entry.getAmount(),
                    entry.getDescription(),
                    entry.getCreatedAt()
            ))
            .toList();

    return new LedgerJournalResponse(
            journal.getId(),
            journal.getOrganizationId(),
            journal.getReferenceId(),
            journal.getDescription(),
            journal.getCreatedAt(),
            entries
    );
}
}
