
package com.tokenledger.gateway.auth;
import com.tokenledger.apikey.entity.ApiKey;
import com.tokenledger.gateway.GatewayRequestContext;
import com.tokenledger.apikey.service.ApiKeyValidationService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;

@Component
public class GatewayAuthenticationInterceptor implements HandlerInterceptor {

    private final ApiKeyValidationService validationService;

    public GatewayAuthenticationInterceptor(
            ApiKeyValidationService validationService) {
        this.validationService = validationService;
    }

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler) throws IOException {

        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (authorization == null || !authorization.startsWith("Bearer ")) {
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            response.setContentType("application/json");
            response.getWriter().write(
                    "{\"error\":\"Missing or invalid Authorization header\"}"
            );
            return false;
        }

        String rawApiKey = authorization.substring(7).trim();

        try {
            ApiKey apiKey = validationService.validateApiKey(rawApiKey);

GatewayRequestContext context = GatewayRequestContext.from(apiKey);

request.setAttribute("gatewayRequestContext", context);

            return true;

        } catch (RuntimeException exception) {
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            response.setContentType("application/json");
            response.getWriter().write(
                    "{\"error\":\"Invalid, revoked, or expired API key\"}"
            );
            return false;
        }
    }
}
