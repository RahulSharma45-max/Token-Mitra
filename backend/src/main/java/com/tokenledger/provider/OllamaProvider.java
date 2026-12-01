package com.tokenledger.provider;

import com.tokenledger.gateway.dto.ChatCompletionRequest;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;

@Service
public class OllamaProvider implements AIProvider {

    private final RestClient restClient;

    public OllamaProvider() {
        this.restClient = RestClient.create();
    }

    @Override
    public String generateResponse(ChatCompletionRequest request) {

        OllamaRequest ollamaRequest = new OllamaRequest(
                "qwen2.5:1.5b",
                request.messages().stream()
                        .map(message -> new OllamaMessage(
                                message.role(),
                                message.content()
                        ))
                        .toList(),
                false
        );

        OllamaResponse response = restClient.post()
                .uri("http://localhost:11434/api/chat")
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