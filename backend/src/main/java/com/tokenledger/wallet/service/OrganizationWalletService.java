
package com.tokenledger.wallet.service;

import com.tokenledger.wallet.entity.OrganizationWallet;
import com.tokenledger.wallet.repository.OrganizationWalletRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrganizationWalletService {

    private final OrganizationWalletRepository walletRepository;

    public OrganizationWalletService(
            OrganizationWalletRepository walletRepository) {
        this.walletRepository = walletRepository;
    }

    @Transactional
    public OrganizationWallet createWallet(Long organizationId) {

        if (walletRepository.existsByOrganizationId(organizationId)) {
            throw new IllegalArgumentException(
                    "Wallet already exists for this organization"
            );
        }

        OrganizationWallet wallet =
                new OrganizationWallet(organizationId);

        return walletRepository.save(wallet);
    }

    public OrganizationWallet getWallet(Long organizationId) {

        return walletRepository.findByOrganizationId(organizationId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Wallet not found for organization: " + organizationId
                ));
    }
}
