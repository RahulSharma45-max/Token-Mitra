
package com.tokenledger.wallet.service;

import com.tokenledger.wallet.entity.OrganizationWallet;
import com.tokenledger.wallet.entity.WalletReservation;
import com.tokenledger.wallet.entity.WalletTransaction;
import com.tokenledger.wallet.exception.InsufficientWalletBalanceException;
import com.tokenledger.wallet.repository.OrganizationWalletRepository;
import com.tokenledger.wallet.repository.WalletReservationRepository;
import com.tokenledger.wallet.repository.WalletTransactionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class WalletSettlementService {

    private final OrganizationWalletRepository walletRepository;
    private final WalletReservationRepository reservationRepository;
    private final WalletTransactionRepository transactionRepository;

    public WalletSettlementService(
            OrganizationWalletRepository walletRepository,
            WalletReservationRepository reservationRepository,
            WalletTransactionRepository transactionRepository
    ) {
        this.walletRepository = walletRepository;
        this.reservationRepository = reservationRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public WalletReservation settle(
            String referenceId,
            BigDecimal actualCost
    ) {
        if (actualCost == null
                || actualCost.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Actual cost cannot be negative or null"
            );
        }

        WalletReservation existing = reservationRepository
                .findByReferenceId(referenceId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Reservation not found")
                );

        // Consistent lock order: wallet first, reservation second.
        OrganizationWallet wallet = walletRepository
                .findByOrganizationIdForUpdate(existing.getOrganizationId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Wallet not found")
                );

        WalletReservation reservation = reservationRepository
                .findByReferenceIdForUpdate(referenceId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Reservation not found")
                );

        if (reservation.getStatus()
                != WalletReservation.ReservationStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Reservation has already been processed"
            );
        }

        actualCost = actualCost.setScale(8, RoundingMode.CEILING);

        BigDecimal reservedAmount = reservation.getReservedAmount();
        BigDecimal difference = reservedAmount.subtract(actualCost);

        if (difference.compareTo(BigDecimal.ZERO) > 0) {

            // Refund unused reserved funds.
            wallet.setBalance(wallet.getBalance().add(difference));

            transactionRepository.save(new WalletTransaction(
                    reservation.getOrganizationId(),
                    wallet.getId(),
                    WalletTransaction.TransactionType.REFUND,
                    difference,
                    "Unused AI request reservation refunded",
                    "REFUND-" + referenceId
            ));

        } else if (difference.compareTo(BigDecimal.ZERO) < 0) {

            // Deduct additional actual cost.
            BigDecimal additionalAmount = difference.abs();

            if (wallet.getBalance().compareTo(additionalAmount) < 0) {
                throw new InsufficientWalletBalanceException(
                        "Insufficient balance for additional AI request cost"
                );
            }

            wallet.setBalance(
                    wallet.getBalance().subtract(additionalAmount)
            );

            transactionRepository.save(new WalletTransaction(
                    reservation.getOrganizationId(),
                    wallet.getId(),
                    WalletTransaction.TransactionType.DEBIT,
                    additionalAmount,
                    "Additional AI request cost",
                    "DEBIT-" + referenceId
            ));
        }

        reservation.settle(actualCost);

        walletRepository.save(wallet);
        reservationRepository.save(reservation);

        return reservation;
    }

    @Transactional
    public WalletReservation release(String referenceId) {

        WalletReservation existing = reservationRepository
                .findByReferenceId(referenceId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Reservation not found")
                );

        // Lock wallet first.
        OrganizationWallet wallet = walletRepository
                .findByOrganizationIdForUpdate(existing.getOrganizationId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Wallet not found")
                );

        // Lock reservation second.
        WalletReservation reservation = reservationRepository
                .findByReferenceIdForUpdate(referenceId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Reservation not found")
                );

        if (reservation.getStatus()
                != WalletReservation.ReservationStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Only active reservations can be released"
            );
        }

        BigDecimal refundAmount = reservation.getReservedAmount();

        wallet.setBalance(wallet.getBalance().add(refundAmount));

        reservation.release();

        transactionRepository.save(new WalletTransaction(
                reservation.getOrganizationId(),
                wallet.getId(),
                WalletTransaction.TransactionType.REFUND,
                refundAmount,
                "AI request reservation released",
                "RELEASE-" + referenceId
        ));

        walletRepository.save(wallet);
        reservationRepository.save(reservation);

        return reservation;
    }
}
