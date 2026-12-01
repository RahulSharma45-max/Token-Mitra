
package com.tokenledger.apikey.controller;

import com.tokenledger.apikey.entity.ApiKey;
import com.tokenledger.apikey.service.ApiKeyValidationService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/api-keys")
public class ApiKeyValidationController {

    private final ApiKeyValidationService validationService;

    public ApiKeyValidationController(
            ApiKeyValidationService validationService) {
        this.validationService = validationService;
    }

    @PostMapping("/validate")
    public ResponseEntity<Map<String, Object>> validateApiKey(
            @RequestHeader(
                    value = "Authorization",
                    required = false
            ) String authorization) {

        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Bearer token is required"));
        }

        String rawApiKey = authorization.substring(7);

        ApiKey apiKey = validationService.validateApiKey(rawApiKey);

        return ResponseEntity.ok(Map.of(
                "valid", true,
                "keyId", apiKey.getId(),
                "keyName", apiKey.getName(),
                "environment", apiKey.getEnvironment(),
                "status", apiKey.getStatus(),
                "organizationId", apiKey.getOrganization().getId()
        ));
    }
}
