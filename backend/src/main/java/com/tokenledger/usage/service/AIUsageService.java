
package com.tokenledger.usage.service;

import com.tokenledger.gateway.GatewayRequestContext;
import com.tokenledger.provider.AIProviderResponse;
import com.tokenledger.usage.dto.AIUsageSummaryResponse;
import com.tokenledger.usage.entity.AIUsageRecord;
import com.tokenledger.usage.repository.AIUsageRepository;

import org.springframework.stereotype.Service;
import com.tokenledger.usage.dto.AIModelUsageSummaryResponse;
import java.util.List;
import java.util.Map;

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

    public AIUsageSummaryResponse getUsageSummary(Long organizationId) {

        Long totalRequests =
                aiUsageRepository.countRequestsByOrganizationId(organizationId);

        Long totalPromptTokens =
                aiUsageRepository.sumPromptTokensByOrganizationId(organizationId);

        Long totalCompletionTokens =
                aiUsageRepository.sumCompletionTokensByOrganizationId(organizationId);

        Long totalTokens =
                aiUsageRepository.sumTotalTokensByOrganizationId(organizationId);

        return new AIUsageSummaryResponse(
                organizationId,
                totalRequests,
                totalPromptTokens,
                totalCompletionTokens,
                totalTokens
        );
    }
    public List<AIModelUsageSummaryResponse> getModelUsageSummary(
        Long organizationId
) {

    List<Map<String, Object>> results =
            aiUsageRepository.getUsageGroupedByModel(organizationId);

    return results.stream()
            .map(row -> new AIModelUsageSummaryResponse(
                    (String) row.get("model"),
                    ((Number) row.get("totalRequests")).longValue(),
                    ((Number) row.get("totalTokens")).longValue()
            ))
            .toList();
}
}
