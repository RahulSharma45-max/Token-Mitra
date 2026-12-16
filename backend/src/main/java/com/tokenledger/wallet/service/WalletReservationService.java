
package com.tokenledger.wallet.service;

import com.tokenledger.usage.repository.AIUsageRepository;
import com.tokenledger.wallet.entity.OrganizationWallet;
import com.tokenledger.wallet.entity.WalletReservation;
import com.tokenledger.wallet.entity.WalletSpendingLimit;
import com.tokenledger.wallet.entity.WalletTransaction;
import com.tokenledger.wallet.exception.InsufficientWalletBalanceException;
import com.tokenledger.wallet.exception.SpendingLimitExceededException;
import com.tokenledger.wallet.repository.OrganizationWalletRepository;
import com.tokenledger.wallet.repository.WalletReservationRepository;
import com.tokenledger.wallet.repository.WalletSpendingLimitRepository;
import com.tokenledger.wallet.repository.WalletTransactionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.UUID;

@Service
public class WalletReservationService {

    private final OrganizationWalletRepository walletRepository;
    private final WalletSpendingLimitRepository limitRepository;
    private final WalletReservationRepository reservationRepository;
    private final WalletTransactionRepository transactionRepository;
    private final AIUsageRepository usageRepository;

    public WalletReservationService(
            OrganizationWalletRepository walletRepository,
            WalletSpendingLimitRepository limitRepository,
            WalletReservationRepository reservationRepository,
            WalletTransactionRepository transactionRepository,
            AIUsageRepository usageRepository
    ) {
        this.walletRepository = walletRepository;
        this.limitRepository = limitRepository;
        this.reservationRepository = reservationRepository;
        this.transactionRepository = transactionRepository;
        this.usageRepository = usageRepository;
    }

    @Transactional
    public WalletReservation reserve(
            Long organizationId,
            BigDecimal estimatedCost
    ) {
        if (estimatedCost == null
                || estimatedCost.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Estimated cost must be greater than zero"
            );
        }

        // Round upward to match wallet precision.
        estimatedCost = estimatedCost.setScale(8, RoundingMode.CEILING);

        // Lock wallet first.
        OrganizationWallet wallet = walletRepository
                .findByOrganizationIdForUpdate(organizationId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Wallet not found")
                );

        // Lock spending limits.
        WalletSpendingLimit limits = limitRepository
                .findByOrganizationIdForUpdate(organizationId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Spending limits not configured"
                        )
                );

        // Per-request spending limit.
        if (estimatedCost.compareTo(limits.getMaxPerRequest()) > 0) {
            throw new SpendingLimitExceededException(
                    "Estimated request cost exceeds the per-request limit"
            );
        }

        LocalDate today = LocalDate.now(ZoneOffset.UTC);

        Instant dayStart = today
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant();

        Instant dayEnd = today
                .plusDays(1)
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant();

        LocalDate firstDayOfMonth = today.withDayOfMonth(1);

        Instant monthStart = firstDayOfMonth
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant();

        Instant monthEnd = firstDayOfMonth
                .plusMonths(1)
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant();

        // Completed daily spending.
        BigDecimal dailyUsage = usageRepository
                .sumCostByOrganizationIdAndDateRange(
                        organizationId, dayStart, dayEnd
                );

        // All currently active reservations.
        BigDecimal activeReservations = reservationRepository
                .sumActiveReservations(
                        organizationId,
                        WalletReservation.ReservationStatus.ACTIVE
                );

        BigDecimal projectedDailySpend = dailyUsage
                .add(activeReservations)
                .add(estimatedCost);

        // Completed monthly spending.
        BigDecimal monthlyUsage = usageRepository
                .sumCostByOrganizationIdAndDateRange(
                        organizationId, monthStart, monthEnd
                );

        BigDecimal projectedMonthlySpend = monthlyUsage
                .add(activeReservations)
                .add(estimatedCost);

        if (projectedDailySpend.compareTo(limits.getDailyLimit()) > 0) {
            throw new SpendingLimitExceededException(
                    "Daily spending limit exceeded"
            );
        }

        if (projectedMonthlySpend.compareTo(limits.getMonthlyLimit()) > 0) {
            throw new SpendingLimitExceededException(
                    "Monthly spending limit exceeded"
            );
        }

        // Check wallet balance.
        if (wallet.getBalance().compareTo(estimatedCost) < 0) {
            throw new InsufficientWalletBalanceException(
                    "Insufficient wallet balance"
            );
        }

        String referenceId = "AI-REQ-" + UUID.randomUUID();

        // Deduct reserved funds.
        wallet.setBalance(
                wallet.getBalance().subtract(estimatedCost)
        );

        WalletReservation reservation = new WalletReservation(
                organizationId,
                wallet.getId(),
                referenceId,
                estimatedCost
        );

        WalletTransaction transaction = new WalletTransaction(
                organizationId,
                wallet.getId(),
                WalletTransaction.TransactionType.RESERVATION,
                estimatedCost,
                "AI request cost reservation",
                "RES-" + UUID.randomUUID()
        );

        walletRepository.save(wallet);
        reservationRepository.save(reservation);
        transactionRepository.save(transaction);

        return reservation;
    }
}
