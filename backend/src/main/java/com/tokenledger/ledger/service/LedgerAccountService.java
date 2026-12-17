
package com.tokenledger.ledger.service;

import com.tokenledger.ledger.entity.LedgerAccount;
import com.tokenledger.ledger.repository.LedgerAccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LedgerAccountService {

    private final LedgerAccountRepository accountRepository;

    public LedgerAccountService(LedgerAccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Transactional
    public LedgerAccount createAccount(
            Long organizationId,
            String accountCode,
            String name,
            LedgerAccount.AccountType accountType,
            LedgerAccount.NormalBalance normalBalance
    ) {
        if (accountRepository.existsByOrganizationIdAndAccountCode(
                organizationId, accountCode)) {
            throw new IllegalArgumentException(
                    "Ledger account code already exists for this organization"
            );
        }

        LedgerAccount account = new LedgerAccount(
                organizationId,
                accountCode,
                name,
                accountType,
                normalBalance
        );

        return accountRepository.save(account);
    }

    @Transactional(readOnly = true)
    public List<LedgerAccount> getAccounts(Long organizationId) {
        return accountRepository.findByOrganizationId(organizationId);
    }
}
