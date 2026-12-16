
package com.tokenledger.wallet.controller;

import com.tokenledger.wallet.dto.SpendingLimitRequest;
import com.tokenledger.wallet.dto.SpendingLimitResponse;
import com.tokenledger.wallet.entity.WalletSpendingLimit;
import com.tokenledger.wallet.service.WalletSpendingLimitService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/wallets/{organizationId}/spending-limits")
public class WalletSpendingLimitController {

    private final WalletSpendingLimitService limitService;

    public WalletSpendingLimitController(
            WalletSpendingLimitService limitService
    ) {
        this.limitService = limitService;
    }

    @PutMapping
    public ResponseEntity<SpendingLimitResponse> configureLimits(
            @PathVariable Long organizationId,
            @Valid @RequestBody SpendingLimitRequest request
    ) {
        WalletSpendingLimit limit =
                limitService.configureLimits(organizationId, request);

        return ResponseEntity.ok(SpendingLimitResponse.from(limit));
    }

    @GetMapping
    public ResponseEntity<SpendingLimitResponse> getLimits(
            @PathVariable Long organizationId
    ) {
        WalletSpendingLimit limit =
                limitService.getLimits(organizationId);

        return ResponseEntity.ok(SpendingLimitResponse.from(limit));
    }
}
