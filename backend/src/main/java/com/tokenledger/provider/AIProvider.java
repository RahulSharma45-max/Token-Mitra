
package com.tokenledger.provider;

import com.tokenledger.gateway.dto.ChatCompletionRequest;

public interface AIProvider {

    AIProviderResponse generateResponse(ChatCompletionRequest request);
}
