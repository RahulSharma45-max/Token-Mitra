
package com.tokenledger.billing.service;

import com.tokenledger.billing.config.PricingProperties;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class AICostCalculationService {

    private static final BigDecimal ONE_MILLION =
            BigDecimal.valueOf(1_000_000);

    private final PricingProperties pricingProperties;

    public AICostCalculationService(
            PricingProperties pricingProperties
    ) {
        this.pricingProperties = pricingProperties;
    }

    public BigDecimal calculateCost(
            String model,
            Integer promptTokens,
            Integer completionTokens
    ) {

        PricingProperties.ModelRates rates =
                pricingProperties.models().get(model);

        if (rates == null) {
            throw new IllegalArgumentException(
                    "Pricing configuration not found for model: " + model
            );
        }

        BigDecimal inputCost = BigDecimal.valueOf(promptTokens)
                .multiply(rates.inputCostPerMillionTokens())
                .divide(ONE_MILLION, 12, RoundingMode.HALF_UP);

        BigDecimal outputCost = BigDecimal.valueOf(completionTokens)
                .multiply(rates.outputCostPerMillionTokens())
                .divide(ONE_MILLION, 12, RoundingMode.HALF_UP);

        return inputCost.add(outputCost);
    }
}
