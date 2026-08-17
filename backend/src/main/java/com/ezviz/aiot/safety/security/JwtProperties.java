package com.ezviz.aiot.safety.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "jwt")
public record JwtProperties(
        String secret,
        Long expiresInSeconds
) {

    public long resolvedExpiresInSeconds() {
        return expiresInSeconds == null || expiresInSeconds < 60 ? 7200 : expiresInSeconds;
    }

    public String resolvedSecret() {
        return secret == null || secret.isBlank() ? "change_me_to_a_long_random_value" : secret;
    }
}
