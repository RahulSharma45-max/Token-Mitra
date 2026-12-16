
package com.tokenledger.wallet.service;

import com.tokenledger.wallet.dto.SpendingLimitRequest;
import com.tokenledger.wallet.entity.OrganizationWallet;
import com.tokenledger.wallet.entity.WalletSpendingLimit;
import com.tokenledger.wallet.repository.OrganizationWalletRepository;
import com.tokenledger.wallet.repository.WalletSpendingLimitRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WalletSpendingLimitService {

    private final WalletSpendingLimitRepository limitRepository;
    private final OrganizationWalletRepository walletRepository;

    public WalletSpendingLimitService(
            WalletSpendingLimitRepository limitRepository,
            OrganizationWalletRepository walletRepository
    ) {
        this.limitRepository = limitRepository;
        this.walletRepository = walletRepository;
    }

    @Transactional
    public WalletSpendingLimit configureLimits(
            Long organizationId,
            SpendingLimitRequest request
    ) {
        // Lock wallet first to serialize operations for this organization.
        OrganizationWallet wallet = walletRepository
                .findByOrganizationIdForUpdate(organizationId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Wallet not found")
                );

        // Lock the existing limits record, if one exists.
        WalletSpendingLimit limit = limitRepository
                .findByOrganizationIdForUpdate(organizationId)
                .orElseGet(() -> new WalletSpendingLimit(
                        wallet.getOrganizationId()
                ));

        if (request.maxPerRequest().compareTo(request.dailyLimit()) > 0
                || request.dailyLimit().compareTo(request.monthlyLimit()) > 0) {
            throw new IllegalArgumentException(
                    "Limits must satisfy: per-request <= daily <= monthly"
            );
        }

        limit.setMaxPerRequest(request.maxPerRequest());
        limit.setDailyLimit(request.dailyLimit());
        limit.setMonthlyLimit(request.monthlyLimit());

        return limitRepository.save(limit);
    }

    public WalletSpendingLimit getLimits(Long organizationId) {
        return limitRepository.findByOrganizationId(organizationId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Spending limits not found for organization: "
                                + organizationId
                ));
    }
}
