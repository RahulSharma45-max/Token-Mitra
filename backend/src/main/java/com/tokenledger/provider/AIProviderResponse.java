package com.tokenledger.provider;

public record AIProviderResponse(
        String content,
        Integer promptTokens,
        Integer completionTokens
) {

    public Integer totalTokens() {
        return promptTokens + completionTokens;
    }
}
