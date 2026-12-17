
package com.tokenledger.ledger.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record LedgerJournalRequest(

        @NotBlank
        @Size(max = 150)
        String referenceId,

        @NotBlank
        @Size(max = 255)
        String description,

        @NotEmpty
        @Size(min = 2)
        List<@Valid LedgerEntryRequest> entries

) {}
