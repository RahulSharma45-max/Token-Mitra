
package com.tokenledger.gateway.config;

import com.tokenledger.gateway.auth.GatewayAuthenticationInterceptor;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class GatewayWebConfig implements WebMvcConfigurer {

    private final GatewayAuthenticationInterceptor authenticationInterceptor;

    public GatewayWebConfig(
            GatewayAuthenticationInterceptor authenticationInterceptor) {
        this.authenticationInterceptor = authenticationInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {

        registry.addInterceptor(authenticationInterceptor)
                .addPathPatterns("/v1/chat/**");
    }
}
