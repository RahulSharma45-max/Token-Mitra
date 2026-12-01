
package com.tokenledger.apikey.service;

import com.tokenledger.apikey.entity.ApiKey;
import com.tokenledger.apikey.entity.ApiKeyStatus;
import com.tokenledger.apikey.repository.ApiKeyRepository;
import com.tokenledger.common.exception.ResourceNotFoundException;
import com.tokenledger.common.exception.ResourceConflictException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@Service
public class ApiKeyValidationService {

    private final ApiKeyRepository apiKeyRepository;

    public ApiKeyValidationService(ApiKeyRepository apiKeyRepository) {
        this.apiKeyRepository = apiKeyRepository;
    }

    @Transactional(noRollbackFor = ResourceConflictException.class)
    public ApiKey validateApiKey(String rawApiKey) {

        if (rawApiKey == null || rawApiKey.isBlank()) {
            throw new ResourceNotFoundException("API key is required");
        }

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

        ApiKey apiKey = apiKeyRepository.findByKeyHash(keyHash)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Invalid API key")
                );

        if (apiKey.getStatus() == ApiKeyStatus.REVOKED) {
            throw new ResourceConflictException("API key has been revoked");
        }

        if (apiKey.getStatus() == ApiKeyStatus.EXPIRED) {
            throw new ResourceConflictException("API key has expired");
        }

        if (apiKey.isExpired()) {
            apiKey.expire();
            apiKeyRepository.save(apiKey);

            throw new ResourceConflictException("API key has expired");
        }

        return apiKey;
    }
}
