
package com.tokenledger.ledger.dto;

import com.tokenledger.ledger.entity.LedgerEntry;

import java.math.BigDecimal;
import java.time.Instant;

public record LedgerEntryResponse(
        Long id,
        Long accountId,
        String accountCode,
        String accountName,
        LedgerEntry.EntryType entryType,
        BigDecimal amount,
        String description,
        Instant createdAt
) {}
