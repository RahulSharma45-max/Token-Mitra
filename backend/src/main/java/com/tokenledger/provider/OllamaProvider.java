
package com.tokenledger.provider;

import com.tokenledger.gateway.dto.ChatCompletionRequest;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;

@Service
public class OllamaProvider implements AIProvider {

    private final RestClient restClient;
    private final AIProperties aiProperties;

    
public OllamaProvider(AIProperties aiProperties) {

    if (!"ollama".equalsIgnoreCase(aiProperties.provider())) {
        throw new IllegalStateException(
                "Unsupported AI provider: " + aiProperties.provider()
        );
    }

    this.aiProperties = aiProperties;

    this.restClient = RestClient.builder()
            .baseUrl(aiProperties.ollama().baseUrl())
            .build();
}


    @Override
    public String generateResponse(ChatCompletionRequest request) {

        OllamaRequest ollamaRequest = new OllamaRequest(
                aiProperties.ollama().model(),
                request.messages().stream()
                        .map(message -> new OllamaMessage(
                                message.role(),
                                message.content()
                        ))
                        .toList(),
                false
        );

        OllamaResponse response = restClient.post()
                .uri("/api/chat")
                .body(ollamaRequest)
                .retrieve()
                .body(OllamaResponse.class);

        if (response == null || response.message() == null) {
            throw new IllegalStateException(
                    "No response received from Ollama"
            );
        }

        return response.message().content();
    }

    private record OllamaRequest(
            String model,
            List<OllamaMessage> messages,
            boolean stream
    ) {}

    private record OllamaMessage(
            String role,
            String content
    ) {}

    private record OllamaResponse(
            OllamaMessage message
    ) {}
}
