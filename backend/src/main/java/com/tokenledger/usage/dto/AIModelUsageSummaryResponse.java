package com.tokenledger.usage.dto;

import java.math.BigDecimal;

public record AIModelUsageSummaryResponse(
        String model,
        Long totalRequests,
        Long totalTokens,
        BigDecimal totalCost
) {}