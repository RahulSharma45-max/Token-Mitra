package com.tokenledger.tenant.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateOrganizationRequest(

        @NotBlank(message = "Organization name is required")
        @Size(max = 100, message = "Organization name must not exceed 100 characters")
        String name,

        @NotBlank(message = "Organization slug is required")
        @Size(max = 100, message = "Organization slug must not exceed 100 characters")
        String slug

) {
}