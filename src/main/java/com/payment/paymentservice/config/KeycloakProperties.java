package com.payment.paymentservice.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "keycloak")
public class KeycloakProperties {
    private String realm;
    private String authServerUrl;
    private String resource;
    private Boolean bearerOnly;
    private Boolean publicClient;
    private String sslRequired;
    private Credentials credentials = new Credentials();

    @Data
    public static class Credentials {
        private String secret;
    }
}
