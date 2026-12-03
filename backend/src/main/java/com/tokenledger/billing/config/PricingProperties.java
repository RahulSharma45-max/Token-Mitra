
package com.tokenledger.billing.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;
import java.util.Map;

@ConfigurationProperties(prefix = "tokenledger.billing")
public record PricingProperties(
        Map<String, ModelRates> models
) {

    public record ModelRates(
            BigDecimal inputCostPerMillionTokens,
            BigDecimal outputCostPerMillionTokens
    ) {
    }
}
