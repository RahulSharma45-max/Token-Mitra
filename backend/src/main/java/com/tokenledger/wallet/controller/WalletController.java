
package com.tokenledger.wallet.controller;

import com.tokenledger.wallet.dto.WalletResponse;
import com.tokenledger.wallet.dto.WalletTopUpRequest;
import com.tokenledger.wallet.dto.WalletTransactionResponse;
import com.tokenledger.wallet.entity.OrganizationWallet;
import com.tokenledger.wallet.entity.WalletTransaction;
import com.tokenledger.wallet.service.OrganizationWalletService;
import com.tokenledger.wallet.service.WalletTransactionService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/wallets")
public class WalletController {

    private final OrganizationWalletService walletService;
    private final WalletTransactionService transactionService;

    public WalletController(
            OrganizationWalletService walletService,
            WalletTransactionService transactionService
    ) {
        this.walletService = walletService;
        this.transactionService = transactionService;
    }

    @PostMapping
    public ResponseEntity<WalletResponse> createWallet(
            @RequestParam Long organizationId
    ) {
        OrganizationWallet wallet =
                walletService.createWallet(organizationId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(WalletResponse.from(wallet));
    }

    @GetMapping("/{organizationId}")
    public ResponseEntity<WalletResponse> getWallet(
            @PathVariable Long organizationId
    ) {
        OrganizationWallet wallet =
                walletService.getWallet(organizationId);

        return ResponseEntity.ok(WalletResponse.from(wallet));
    }

    @PostMapping("/{organizationId}/top-up")
    public ResponseEntity<WalletTransactionResponse> topUp(
            @PathVariable Long organizationId,
            @Valid @RequestBody WalletTopUpRequest request
    ) {
        WalletTransaction transaction =
                transactionService.topUp(organizationId, request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(WalletTransactionResponse.from(transaction));
    }
    @GetMapping("/{organizationId}/transactions")
public ResponseEntity<java.util.List<WalletTransactionResponse>> getTransactionHistory(
        @PathVariable Long organizationId
) {
    java.util.List<WalletTransactionResponse> transactions =
            transactionService.getTransactionHistory(organizationId)
                    .stream()
                    .map(WalletTransactionResponse::from)
                    .toList();

    return ResponseEntity.ok(transactions);
}
}
