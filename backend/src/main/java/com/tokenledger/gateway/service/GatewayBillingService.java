
package com.tokenledger.gateway.service;

import com.tokenledger.gateway.GatewayRequestContext;
import com.tokenledger.provider.AIProviderResponse;
import com.tokenledger.usage.entity.AIUsageRecord;
import com.tokenledger.usage.service.AIUsageService;
import com.tokenledger.wallet.entity.WalletReservation;
import com.tokenledger.wallet.service.WalletSettlementService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GatewayBillingService {

    private final AIUsageService aiUsageService;
    private final WalletSettlementService settlementService;

    public GatewayBillingService(
            AIUsageService aiUsageService,
            WalletSettlementService settlementService
    ) {
        this.aiUsageService = aiUsageService;
        this.settlementService = settlementService;
    }

    @Transactional
    public AIUsageRecord recordAndSettle(
            GatewayRequestContext context,
            String model,
            AIProviderResponse response,
            String reservationReference
    ) {

        // Calculate actual cost and persist usage.
        AIUsageRecord usageRecord = aiUsageService.recordUsage(
                context,
                model,
                response
        );

        // Settle using the exact cost recorded in the database.
        settlementService.settle(
                reservationReference,
                usageRecord.getCost()
        );

        return usageRecord;
    }
}
