package com.tokenledger.apikey.dto;

import com.tokenledger.apikey.entity.ApiKeyEnvironment;
import jakarta.validation.constraints.*;

import java.time.Instant;

public record CreateApiKeyRequest(

        @NotNull(message = "Organization ID is required")
        @Positive(message = "Organization ID must be positive")
        Long organizationId,

        @NotBlank(message = "API key name is required")
        @Size(max = 100, message = "API key name must not exceed 100 characters")
        String name,

        @NotNull(message = "Environment is required")
        ApiKeyEnvironment environment,

        @NotNull(message = "Requests per minute is required")
        @Min(value = 1, message = "RPM must be at least 1")
        @Max(value = 10000, message = "RPM cannot exceed 10000")
        Integer requestsPerMinute,

        @Future(message = "Expiration date must be in the future")
        Instant expiresAt
) {
}