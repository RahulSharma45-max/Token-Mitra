
package com.tokenledger.gateway.controller;

import com.tokenledger.billing.service.AIRequestCostEstimator;
import com.tokenledger.gateway.GatewayRequestContext;
import com.tokenledger.gateway.dto.ChatCompletionRequest;
import com.tokenledger.gateway.dto.ChatCompletionResponse;
import com.tokenledger.gateway.service.GatewayBillingService;
import com.tokenledger.provider.AIProvider;
import com.tokenledger.provider.AIProviderResponse;
import com.tokenledger.wallet.entity.WalletReservation;
import com.tokenledger.wallet.service.WalletReservationService;
import com.tokenledger.wallet.service.WalletSettlementService;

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

    private final AIProvider aiProvider;
    private final AIRequestCostEstimator costEstimator;
    private final WalletReservationService reservationService;
    private final WalletSettlementService settlementService;
    private final GatewayBillingService billingService;

    public ChatCompletionController(
            AIProvider aiProvider,
            AIRequestCostEstimator costEstimator,
            WalletReservationService reservationService,
            WalletSettlementService settlementService,
            GatewayBillingService billingService
    ) {
        this.aiProvider = aiProvider;
        this.costEstimator = costEstimator;
        this.reservationService = reservationService;
        this.settlementService = settlementService;
        this.billingService = billingService;
    }

    @PostMapping("/completions")
    public ResponseEntity<ChatCompletionResponse> createCompletion(
            @RequestBody @Valid ChatCompletionRequest request,
            HttpServletRequest httpRequest
    ) {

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

        // Step 1: Estimate maximum request cost.
        var estimatedCost = costEstimator.estimateCost(request);

        // Step 2: Reserve wallet funds.
        WalletReservation reservation = reservationService.reserve(
                context.organizationId(),
                estimatedCost
        );

        try {

            // Step 3: Call configured AI provider.
            AIProviderResponse aiResponse =
                    aiProvider.generateResponse(request);

            // Step 4 and 5: Persist usage and settle wallet atomically.
            billingService.recordAndSettle(
                    context,
                    request.model(),
                    aiResponse,
                    reservation.getReferenceId()
            );

            // Step 6: Build OpenAI-compatible response.
            ChatCompletionResponse response =
                    new ChatCompletionResponse(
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

        } catch (RuntimeException exception) {

            // Step 7: Release reserved funds if inference or billing fails.
            try {
                settlementService.release(
                        reservation.getReferenceId()
                );

            } catch (RuntimeException releaseException) {

                exception.addSuppressed(releaseException);

                log.error(
                        "CRITICAL: Failed to release reservation {}. Manual recovery required.",
                        reservation.getReferenceId(),
                        releaseException
                );
            }

            throw exception;
        }
    }
}
