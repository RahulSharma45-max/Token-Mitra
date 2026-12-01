package com.tokenledger.apikey.dto;

import com.tokenledger.apikey.entity.ApiKeyEnvironment;
import com.tokenledger.apikey.entity.ApiKeyStatus;

import java.time.Instant;

public record ApiKeyListResponse(
        Long id,
        String name,
        String keyPrefix,
        ApiKeyEnvironment environment,
        ApiKeyStatus status,
        Integer requestsPerMinute,
        Instant createdAt,
        Instant expiresAt,
        Instant revokedAt,
        Long organizationId
) {
}