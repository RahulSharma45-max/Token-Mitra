package com.tokenledger.usage.dto;

public record AIModelUsageSummaryResponse(
        String model,
        Long totalRequests,
        Long totalTokens
) {
}