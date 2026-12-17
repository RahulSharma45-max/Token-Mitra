
package com.tokenledger.ledger.dto;

import java.time.Instant;
import java.util.List;

public record LedgerJournalResponse(
        Long id,
        Long organizationId,
        String referenceId,
        String description,
        Instant createdAt,
        List<LedgerEntryResponse> entries
) {}
