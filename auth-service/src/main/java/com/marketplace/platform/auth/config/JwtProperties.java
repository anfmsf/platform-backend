package com.marketplace.platform.auth.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "app.jwt")
public class JwtProperties {

    private String secret = "default-secret-change-in-production-min-256-bits";
    private long accessTokenValiditySeconds = 3600L;
    private long refreshTokenValiditySeconds = 86400L * 7; // 7 days
    private String issuer = "marketplace-auth";
}
