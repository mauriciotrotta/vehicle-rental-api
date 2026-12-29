package com.ironhack.vehiclerental.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * JWT settings bound from the app.jwt.* properties.
 *
 * @param secret            Base64 encoded signing key, at least 32 bytes
 * @param expirationMinutes how long a token stays valid
 */
@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(String secret, long expirationMinutes) {
}
