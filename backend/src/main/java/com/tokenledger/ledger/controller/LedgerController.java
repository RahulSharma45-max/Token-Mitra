
package com.tokenledger.ledger.controller;

import com.tokenledger.ledger.dto.LedgerJournalRequest;
import com.tokenledger.ledger.dto.LedgerJournalResponse;
import com.tokenledger.ledger.entity.LedgerAccount;
import com.tokenledger.ledger.entity.LedgerJournal;
import com.tokenledger.ledger.service.LedgerAccountService;
import com.tokenledger.ledger.service.LedgerJournalService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/ledger")
public class LedgerController {

    private final LedgerAccountService accountService;
    private final LedgerJournalService journalService;

    public LedgerController(
            LedgerAccountService accountService,
            LedgerJournalService journalService
    ) {
        this.accountService = accountService;
        this.journalService = journalService;
    }

    @PostMapping("/accounts")
    @ResponseStatus(HttpStatus.CREATED)
    public LedgerAccount createAccount(
            @RequestParam Long organizationId,
            @RequestParam String accountCode,
            @RequestParam String name,
            @RequestParam LedgerAccount.AccountType accountType,
            @RequestParam LedgerAccount.NormalBalance normalBalance
    ) {
        return accountService.createAccount(
                organizationId,
                accountCode,
                name,
                accountType,
                normalBalance
        );
    }

    @GetMapping("/accounts")
    public List<LedgerAccount> getAccounts(
            @RequestParam Long organizationId
    ) {
        return accountService.getAccounts(organizationId);
    }

    @PostMapping("/journals")
    @ResponseStatus(HttpStatus.CREATED)
    public LedgerJournalResponse createJournal(
            @RequestParam Long organizationId,
            @Valid @RequestBody LedgerJournalRequest request
    ) {
        LedgerJournal journal = journalService.createJournal(
                organizationId,
                request
        );

        return journalService.getJournal(
                organizationId,
                journal.getReferenceId()
        );
    }

    @GetMapping("/journals/{referenceId}")
    public LedgerJournalResponse getJournal(
            @RequestParam Long organizationId,
            @PathVariable String referenceId
    ) {
        return journalService.getJournal(organizationId, referenceId);
    }
}
