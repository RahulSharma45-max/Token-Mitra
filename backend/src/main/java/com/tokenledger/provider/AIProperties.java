package com.tokenledger.provider;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "tokenledger.ai")
public record AIProperties(
        String provider,
        Ollama ollama
) {
    public record Ollama(
            String baseUrl,
            String model
    ) {}
}
