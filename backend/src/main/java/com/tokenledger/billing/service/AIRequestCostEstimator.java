
package com.tokenledger.billing.service;

import com.tokenledger.billing.config.PricingProperties;
import com.tokenledger.gateway.dto.ChatCompletionRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class AIRequestCostEstimator {

    private static final BigDecimal ONE_MILLION =
            BigDecimal.valueOf(1_000_000);

    private static final int DEFAULT_MAX_TOKENS = 512;

    private final PricingProperties pricingProperties;
    private final PromptTokenEstimator promptTokenEstimator;

    public AIRequestCostEstimator(
            PricingProperties pricingProperties,
            PromptTokenEstimator promptTokenEstimator
    ) {
        this.pricingProperties = pricingProperties;
        this.promptTokenEstimator = promptTokenEstimator;
    }

    public BigDecimal estimateCost(ChatCompletionRequest request) {

        PricingProperties.ModelRates rates =
                pricingProperties.models().get(request.model());

        if (rates == null) {
            throw new IllegalArgumentException(
                    "Pricing configuration not found for model: "
                            + request.model()
            );
        }

        int estimatedPromptTokens =
                promptTokenEstimator.estimateTokens(request);

        int maxCompletionTokens = request.max_tokens() != null
                ? request.max_tokens()
                : DEFAULT_MAX_TOKENS;

        BigDecimal inputCost = BigDecimal.valueOf(estimatedPromptTokens)
                .multiply(rates.inputCostPerMillionTokens());

        BigDecimal outputCost = BigDecimal.valueOf(maxCompletionTokens)
                .multiply(rates.outputCostPerMillionTokens());

        return inputCost.add(outputCost)
                .divide(ONE_MILLION, 12, RoundingMode.HALF_UP);
    }
}
