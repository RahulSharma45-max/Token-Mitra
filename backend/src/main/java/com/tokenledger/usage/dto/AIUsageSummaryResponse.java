package com.tokenledger.usage.dto;

public record AIUsageSummaryResponse(
        Long organizationId,
        Long totalRequests,
        Long totalPromptTokens,
        Long totalCompletionTokens,
        Long totalTokens
) {
}