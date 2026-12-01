
package com.tokenledger.apikey.service;

import com.tokenledger.apikey.dto.ApiKeyListResponse;
import com.tokenledger.apikey.dto.CreateApiKeyRequest;
import com.tokenledger.apikey.dto.CreateApiKeyResponse;
import com.tokenledger.apikey.entity.ApiKey;
import com.tokenledger.apikey.entity.ApiKeyEnvironment;
import com.tokenledger.apikey.entity.ApiKeyStatus;
import com.tokenledger.apikey.repository.ApiKeyRepository;
import com.tokenledger.common.exception.ResourceNotFoundException;
import com.tokenledger.tenant.entity.Organization;
import com.tokenledger.tenant.repository.OrganizationRepository;

import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HexFormat;
import java.util.List;
import com.tokenledger.common.exception.ResourceConflictException;

@Service
public class ApiKeyService {

    private final ApiKeyRepository apiKeyRepository;
    private final OrganizationRepository organizationRepository;

    private final SecureRandom secureRandom = new SecureRandom();

    public ApiKeyService(
            ApiKeyRepository apiKeyRepository,
            OrganizationRepository organizationRepository) {

        this.apiKeyRepository = apiKeyRepository;
        this.organizationRepository = organizationRepository;
    }

    public CreateApiKeyResponse createApiKey(CreateApiKeyRequest request) {

        // 1. Find the organization
        Organization organization = organizationRepository
                .findById(request.organizationId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Organization not found with id: " + request.organizationId()
                ));

        // 2. Generate a secure random API key
        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);

        String randomSecret = HexFormat.of().formatHex(randomBytes);

        String environmentPrefix =
                request.environment() == ApiKeyEnvironment.LIVE
                        ? "tl_live_"
                        : "tl_test_";

        String rawApiKey = environmentPrefix + randomSecret;

        // 3. Generate SHA-256 hash
        String keyHash;

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hashBytes = digest.digest(
                    rawApiKey.getBytes(StandardCharsets.UTF_8)
            );

            keyHash = HexFormat.of().formatHex(hashBytes);

        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "SHA-256 algorithm is unavailable", exception
            );
        }

        // 4. Extract a short prefix
        String keyPrefix = rawApiKey.substring(0, 12);

        // 5. Create API key entity
        ApiKey apiKey = new ApiKey(
                keyHash,
                keyPrefix,
                request.name(),
                request.environment(),
                request.requestsPerMinute(),
                request.expiresAt(),
                organization
        );

        // 6. Save in MySQL
        ApiKey savedApiKey = apiKeyRepository.save(apiKey);

        // 7. Return original key only once
        return new CreateApiKeyResponse(
                savedApiKey.getId(),
                savedApiKey.getName(),
                rawApiKey,
                savedApiKey.getKeyPrefix(),
                savedApiKey.getEnvironment(),
                savedApiKey.getStatus(),
                savedApiKey.getRequestsPerMinute(),
                savedApiKey.getCreatedAt(),
                savedApiKey.getExpiresAt(),
                organization.getId()
        );
    }

    public List<ApiKeyListResponse> getApiKeysByOrganization(
            Long organizationId) {

        // Verify that the organization exists
        organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Organization not found with id: " + organizationId
                ));

        // Retrieve and convert API keys into response DTOs
        return apiKeyRepository.findByOrganizationId(organizationId)
        .stream()
        .map(apiKey -> {
            checkAndUpdateExpiration(apiKey);

            return new ApiKeyListResponse(
                    apiKey.getId(),
                    apiKey.getName(),
                    apiKey.getKeyPrefix(),
                    apiKey.getEnvironment(),
                    apiKey.getStatus(),
                    apiKey.getRequestsPerMinute(),
                    apiKey.getCreatedAt(),
                    apiKey.getExpiresAt(),
                    apiKey.getRevokedAt(),
                    apiKey.getOrganization().getId()
            );
        })
        .toList();
    }
    public void revokeApiKey(Long id) {

    // Find the API key
    ApiKey apiKey = apiKeyRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                    "API key not found with id: " + id
            ));

    // Prevent revoking an already revoked key
    if (apiKey.getStatus() == ApiKeyStatus.REVOKED) {
    throw new ResourceConflictException("API key is already revoked");
}

    // Revoke the key
    apiKey.revoke();

    // Save the updated status
    apiKeyRepository.save(apiKey);
}
public void checkAndUpdateExpiration(ApiKey apiKey) {

    if (apiKey.getStatus() == ApiKeyStatus.ACTIVE
            && apiKey.isExpired()) {

        apiKey.expire();

        apiKeyRepository.save(apiKey);
    }
}
}
