
package com.tokenledger.gateway.controller;

import com.tokenledger.gateway.GatewayRequestContext;
import com.tokenledger.gateway.dto.ChatCompletionRequest;
import com.tokenledger.gateway.dto.ChatCompletionResponse;
import com.tokenledger.provider.AIProvider;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import com.tokenledger.provider.AIProviderResponse;
import com.tokenledger.usage.service.AIUsageService;

@RestController
@RequestMapping("/v1/chat")
public class ChatCompletionController {

    private static final Logger log =
            LoggerFactory.getLogger(ChatCompletionController.class);

    private final AIProvider aiProvider;
    private final AIUsageService aiUsageService;

    public ChatCompletionController(
        AIProvider aiProvider,
        AIUsageService aiUsageService
) {
    this.aiProvider = aiProvider;
    this.aiUsageService = aiUsageService;
}

    @PostMapping("/completions")
    public ResponseEntity<ChatCompletionResponse> createCompletion(
            @RequestBody @Valid ChatCompletionRequest request,
            HttpServletRequest httpRequest) {

        GatewayRequestContext context =
                (GatewayRequestContext) httpRequest.getAttribute(
                        "gatewayRequestContext"
                );

        log.info(
                "Processing request for organizationId={}, apiKeyId={}, environment={}",
                context.organizationId(),
                context.apiKeyId(),
                context.environment()
        );

        // Send the user's messages to the configured AI provider.
        AIProviderResponse aiResponse = aiProvider.generateResponse(request);
        aiUsageService.recordUsage(
        context,
        request.model(),
        aiResponse
);

        ChatCompletionResponse response = new ChatCompletionResponse(
        "chatcmpl-" + UUID.randomUUID(),
        "chat.completion",
        Instant.now().getEpochSecond(),
        request.model(),
        List.of(
                new ChatCompletionResponse.Choice(
                        0,
                        new ChatCompletionResponse.Message(
                                "assistant",
                                aiResponse.content()
                        ),
                        "stop"
                )
        ),
        new ChatCompletionResponse.Usage(
                aiResponse.promptTokens(),
                aiResponse.completionTokens(),
                aiResponse.totalTokens()
        )
);

        return ResponseEntity.ok(response);
    }
}
