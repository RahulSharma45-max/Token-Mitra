
package com.tokenledger.usage.service;

import com.tokenledger.gateway.GatewayRequestContext;
import com.tokenledger.provider.AIProviderResponse;
import com.tokenledger.usage.entity.AIUsageRecord;
import com.tokenledger.usage.repository.AIUsageRepository;

import org.springframework.stereotype.Service;

@Service
public class AIUsageService {

    private final AIUsageRepository aiUsageRepository;

    public AIUsageService(AIUsageRepository aiUsageRepository) {
        this.aiUsageRepository = aiUsageRepository;
    }

    public AIUsageRecord recordUsage(
            GatewayRequestContext context,
            String model,
            AIProviderResponse response
    ) {

        AIUsageRecord usageRecord = new AIUsageRecord(
                context.organizationId(),
                context.apiKeyId(),
                model,
                response.promptTokens(),
                response.completionTokens(),
                response.totalTokens()
        );

        return aiUsageRepository.save(usageRecord);
    }
}
