package com.tokenledger.billing.config;

import java.math.BigDecimal;

public record ModelPricing(
        String model,
        BigDecimal inputCostPerMillionTokens,
        BigDecimal outputCostPerMillionTokens
) {
}