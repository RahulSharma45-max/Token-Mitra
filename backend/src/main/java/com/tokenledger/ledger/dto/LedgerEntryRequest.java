
package com.tokenledger.ledger.dto;

import com.tokenledger.ledger.entity.LedgerEntry;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record LedgerEntryRequest(

        @NotNull
        Long accountId,

        @NotNull
        LedgerEntry.EntryType entryType,

        @NotNull
        @DecimalMin(value = "0.00000001")
        BigDecimal amount,

        @Size(max = 255)
        String description

) {}
