
package com.tokenledger.gateway;

import com.tokenledger.apikey.entity.ApiKey;
import com.tokenledger.tenant.entity.Organization;

public record GatewayRequestContext(
        Long apiKeyId,
        Long organizationId,
        String organizationName,
        String environment
) {

    public static GatewayRequestContext from(ApiKey apiKey) {

        Organization organization = apiKey.getOrganization();

        return new GatewayRequestContext(
                apiKey.getId(),
                organization.getId(),
                organization.getName(),
                apiKey.getEnvironment().name()
        );
    }
}
