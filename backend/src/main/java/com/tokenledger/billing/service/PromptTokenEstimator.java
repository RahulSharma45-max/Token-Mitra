
package com.tokenledger.billing.service;

import com.tokenledger.gateway.dto.ChatCompletionRequest;
import org.springframework.stereotype.Service;

@Service
public class PromptTokenEstimator {

    private static final int CHARACTERS_PER_TOKEN = 3;

    public int estimateTokens(ChatCompletionRequest request) {

        int totalCharacters = request.messages()
                .stream()
                .mapToInt(message ->
                        message.role().length() + message.content().length()
                )
                .sum();

        return Math.max(
                1,
                (int) Math.ceil(
                        (double) totalCharacters / CHARACTERS_PER_TOKEN
                )
        );
    }
}
