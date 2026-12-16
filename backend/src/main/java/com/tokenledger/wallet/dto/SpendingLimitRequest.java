
package com.tokenledger.wallet.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record SpendingLimitRequest(

        @NotNull(message = "Maximum per-request limit is required")
        @DecimalMin("0.01")
        @Digits(integer = 12, fraction = 8)
        BigDecimal maxPerRequest,

        @NotNull(message = "Daily limit is required")
        @DecimalMin("0.01")
        @Digits(integer = 12, fraction = 8)
        BigDecimal dailyLimit,

        @NotNull(message = "Monthly limit is required")
        @DecimalMin("0.01")
        @Digits(integer = 12, fraction = 8)
        BigDecimal monthlyLimit

) {}
