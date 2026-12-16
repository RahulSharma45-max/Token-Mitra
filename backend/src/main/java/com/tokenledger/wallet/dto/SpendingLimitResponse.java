
package com.tokenledger.wallet.dto;

import com.tokenledger.wallet.entity.WalletSpendingLimit;

import java.math.BigDecimal;
import java.time.Instant;

public record SpendingLimitResponse(
        Long id,
        Long organizationId,
        BigDecimal maxPerRequest,
        BigDecimal dailyLimit,
        BigDecimal monthlyLimit,
        Instant createdAt,
        Instant updatedAt
) {
    public static SpendingLimitResponse from(
            WalletSpendingLimit limit
    ) {
        return new SpendingLimitResponse(
                limit.getId(),
                limit.getOrganizationId(),
                limit.getMaxPerRequest(),
                limit.getDailyLimit(),
                limit.getMonthlyLimit(),
                limit.getCreatedAt(),
                limit.getUpdatedAt()
        );
    }
}
