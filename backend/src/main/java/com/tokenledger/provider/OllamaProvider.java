package com.tokenledger.provider;

import com.tokenledger.gateway.dto.ChatCompletionRequest;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;

@Service
public class OllamaProvider implements AIProvider {

    private static final int DEFAULT_MAX_TOKENS = 512;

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
    public AIProviderResponse generateResponse(ChatCompletionRequest request) {

        String configuredModel = aiProperties.ollama().model();

        // Prevent model and pricing mismatches.
        if (!configuredModel.equals(request.model())) {
            throw new IllegalArgumentException(
                    "Requested model is not available. Configured model: "
                            + configuredModel
            );
        }

        int maxTokens = request.max_tokens() != null
                ? request.max_tokens()
                : DEFAULT_MAX_TOKENS;

        OllamaRequest ollamaRequest = new OllamaRequest(
                configuredModel,
                request.messages().stream()
                        .map(message -> new OllamaMessage(
                                message.role(),
                                message.content()
                        ))
                        .toList(),
                false,
                new OllamaOptions(maxTokens)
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

        if (response.promptEvalCount() == null
                || response.evalCount() == null) {
            throw new IllegalStateException(
                    "Ollama did not return token usage information"
            );
        }

        return new AIProviderResponse(
                response.message().content(),
                response.promptEvalCount(),
                response.evalCount()
        );
    }

    private record OllamaRequest(
            String model,
            List<OllamaMessage> messages,
            boolean stream,
            OllamaOptions options
    ) {}

    private record OllamaOptions(
            int num_predict
    ) {}

    private record OllamaMessage(
            String role,
            String content
    ) {}

    private record OllamaResponse(
            OllamaMessage message,
            Integer prompt_eval_count,
            Integer eval_count
    ) {
        public Integer promptEvalCount() {
            return prompt_eval_count;
        }

        public Integer evalCount() {
            return eval_count;
        }
    }
}
