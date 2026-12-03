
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
import com.tokenledger.billing.service.AICostCalculationService;
import java.math.BigDecimal;

@Service
public class AIUsageService {

    private final AIUsageRepository aiUsageRepository;
    private final AICostCalculationService costCalculationService;

    public AIUsageService(
        AIUsageRepository aiUsageRepository,
        AICostCalculationService costCalculationService
        ) {
        this.aiUsageRepository = aiUsageRepository;
        this.costCalculationService = costCalculationService;
        }

    public AIUsageRecord recordUsage(
        GatewayRequestContext context,
        String model,
        AIProviderResponse response
) {

    var cost = costCalculationService.calculateCost(
            model,
            response.promptTokens(),
            response.completionTokens()
    );

    AIUsageRecord usageRecord = new AIUsageRecord(
            context.organizationId(),
            context.apiKeyId(),
            model,
            response.promptTokens(),
            response.completionTokens(),
            response.totalTokens(),
            cost
    );

    return aiUsageRepository.save(usageRecord);
}

    public AIUsageSummaryResponse getUsageSummary(Long organizationId) {

    return new AIUsageSummaryResponse(
            organizationId,
            aiUsageRepository.countRequestsByOrganizationId(organizationId),
            aiUsageRepository.sumPromptTokensByOrganizationId(organizationId),
            aiUsageRepository.sumCompletionTokensByOrganizationId(organizationId),
            aiUsageRepository.sumTotalTokensByOrganizationId(organizationId),
            aiUsageRepository.sumCostByOrganizationId(organizationId)
    );
}
    public List<AIModelUsageSummaryResponse> getModelUsageSummary(
        Long organizationId
) {
    return aiUsageRepository.getUsageGroupedByModel(organizationId)
            .stream()
            .map(row -> new AIModelUsageSummaryResponse(
                    (String) row.get("model"),
                    ((Number) row.get("totalRequests")).longValue(),
                    ((Number) row.get("totalTokens")).longValue(),
                    (BigDecimal) row.get("totalCost")
            ))
            .toList();
}
}
