package com.tokenledger.provider;

import com.tokenledger.gateway.dto.ChatCompletionRequest;

public interface AIProvider {

    String generateResponse(ChatCompletionRequest request);
}