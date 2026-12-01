package com.tokenledger.apikey.controller;

import com.tokenledger.apikey.dto.CreateApiKeyRequest;
import com.tokenledger.apikey.dto.CreateApiKeyResponse;
import com.tokenledger.apikey.service.ApiKeyService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import com.tokenledger.apikey.dto.ApiKeyListResponse;

@RestController
@RequestMapping("/api/v1/api-keys")
public class ApiKeyController {

    private final ApiKeyService apiKeyService;

    public ApiKeyController(ApiKeyService apiKeyService) {
        this.apiKeyService = apiKeyService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CreateApiKeyResponse createApiKey(
            @Valid @RequestBody CreateApiKeyRequest request) {

        return apiKeyService.createApiKey(request);
    }
    @GetMapping
public List<ApiKeyListResponse> getApiKeysByOrganization(
        @RequestParam Long organizationId) {

    return apiKeyService.getApiKeysByOrganization(organizationId);
}
@PatchMapping("/{id}/revoke")
@ResponseStatus(HttpStatus.NO_CONTENT)
public void revokeApiKey(@PathVariable Long id) {
    apiKeyService.revokeApiKey(id);
}
}