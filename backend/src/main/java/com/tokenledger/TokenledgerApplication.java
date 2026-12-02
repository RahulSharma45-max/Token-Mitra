
package com.tokenledger;

import com.tokenledger.provider.AIProperties;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(AIProperties.class)
public class TokenledgerApplication {

    public static void main(String[] args) {
        SpringApplication.run(TokenledgerApplication.class, args);
    }
}
