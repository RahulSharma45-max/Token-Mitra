
package com.tokenledger.wallet.service;

import com.tokenledger.wallet.dto.WalletTopUpRequest;
import com.tokenledger.wallet.entity.OrganizationWallet;
import com.tokenledger.wallet.entity.WalletTransaction;
import com.tokenledger.wallet.repository.OrganizationWalletRepository;
import com.tokenledger.wallet.repository.WalletTransactionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class WalletTransactionService {

    private final OrganizationWalletRepository walletRepository;
    private final WalletTransactionRepository transactionRepository;

    public WalletTransactionService(
            OrganizationWalletRepository walletRepository,
            WalletTransactionRepository transactionRepository
    ) {
        this.walletRepository = walletRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public WalletTransaction topUp(
            Long organizationId,
            WalletTopUpRequest request
    ) {
        // Lock the wallet to prevent concurrent balance updates.
        OrganizationWallet wallet = walletRepository
                .findByOrganizationIdForUpdate(organizationId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Wallet not found")
                );

        // Prevent duplicate transaction references.
        if (transactionRepository.existsByReferenceId(
                request.referenceId())) {
            throw new IllegalArgumentException(
                    "Transaction reference already exists"
            );
        }

        // Increase wallet balance.
        wallet.setBalance(
                wallet.getBalance().add(request.amount())
        );

        // Create an auditable credit transaction.
        WalletTransaction transaction = new WalletTransaction(
                organizationId,
                wallet.getId(),
                WalletTransaction.TransactionType.CREDIT,
                request.amount(),
                request.description(),
                request.referenceId()
        );
        

        // Both operations commit or roll back together.
        walletRepository.save(wallet);
        
        return transactionRepository.save(transaction);
    }
    public List<WalletTransaction> getTransactionHistory(
        Long organizationId
) {
    return transactionRepository
            .findByOrganizationIdOrderByCreatedAtDesc(organizationId);
}

}
