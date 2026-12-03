
package com.tokenledger;

import com.tokenledger.provider.AIProperties;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import com.tokenledger.billing.config.PricingProperties;

@SpringBootApplication
@EnableConfigurationProperties({
        AIProperties.class,
        PricingProperties.class
})
public class TokenledgerApplication {

    public static void main(String[] args) {
        SpringApplication.run(TokenledgerApplication.class, args);
    }
}
