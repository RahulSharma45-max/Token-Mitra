
package com.tokenledger.wallet.dto;

import com.tokenledger.wallet.entity.OrganizationWallet;
import java.math.BigDecimal;
import java.time.Instant;

public record WalletResponse(
        Long id,
        Long organizationId,
        BigDecimal balance,
        String currency,
        Instant createdAt,
        Instant updatedAt
) {
    public static WalletResponse from(OrganizationWallet wallet) {
        return new WalletResponse(
                wallet.getId(),
                wallet.getOrganizationId(),
                wallet.getBalance(),
                wallet.getCurrency(),
                wallet.getCreatedAt(),
                wallet.getUpdatedAt()
        );
    }
}
