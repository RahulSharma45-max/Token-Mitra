package com.tokenledger.usage.dto;

import java.math.BigDecimal;

public record AIUsageSummaryResponse(
        Long organizationId,
        Long totalRequests,
        Long totalPromptTokens,
        Long totalCompletionTokens,
        Long totalTokens,
        BigDecimal totalCost
) {}