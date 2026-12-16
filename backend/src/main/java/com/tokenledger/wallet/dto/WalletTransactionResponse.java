
package com.tokenledger.wallet.dto;

import com.tokenledger.wallet.entity.WalletTransaction;

import java.math.BigDecimal;
import java.time.Instant;

public record WalletTransactionResponse(
        Long id,
        Long organizationId,
        Long walletId,
        String type,
        BigDecimal amount,
        String description,
        String referenceId,
        Instant createdAt
) {
    public static WalletTransactionResponse from(
            WalletTransaction transaction
    ) {
        return new WalletTransactionResponse(
                transaction.getId(),
                transaction.getOrganizationId(),
                transaction.getWalletId(),
                transaction.getType().name(),
                transaction.getAmount(),
                transaction.getDescription(),
                transaction.getReferenceId(),
                transaction.getCreatedAt()
        );
    }
}
