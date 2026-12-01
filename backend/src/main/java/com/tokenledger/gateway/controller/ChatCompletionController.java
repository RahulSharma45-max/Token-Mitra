
package com.tokenledger.gateway.controller;

import com.tokenledger.gateway.GatewayRequestContext;
import com.tokenledger.gateway.dto.ChatCompletionRequest;
import com.tokenledger.gateway.dto.ChatCompletionResponse;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/chat")
public class ChatCompletionController {

    private static final Logger log =
            LoggerFactory.getLogger(ChatCompletionController.class);

    @PostMapping("/completions")
    public ResponseEntity<ChatCompletionResponse> createCompletion(
            @RequestBody @Valid ChatCompletionRequest request,
            HttpServletRequest httpRequest) {

        GatewayRequestContext context =
                (GatewayRequestContext) httpRequest.getAttribute("gatewayRequestContext");
                //System.out.println("DEBUG: Gateway context = " + context);

        log.info(
                "Processing request for organizationId={}, apiKeyId={}, environment={}",
                context.organizationId(),
                context.apiKeyId(),
                context.environment()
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
                                        "This is a mock response from TokenLedger Gateway. Real AI provider integration is coming soon."
                                ),
                                "stop"
                        )
                ),
                new ChatCompletionResponse.Usage(10, 20, 30)
        );

        return ResponseEntity.ok(response);
    }
}
