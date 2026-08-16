package com.campusos.auth.service;

import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class RefreshTokenService {

    private static final String PREFIX = "auth:refresh:";
    private final SecureRandom secureRandom = new SecureRandom();
    private final StringRedisTemplate redisTemplate;
    private final long refreshExpirationSeconds;

    public RefreshTokenService(StringRedisTemplate redisTemplate,
                               @Value("${campusos.jwt.refresh-expiration-seconds}") long refreshExpirationSeconds) {
        this.redisTemplate = redisTemplate;
        this.refreshExpirationSeconds = refreshExpirationSeconds;
    }

    public String issue(String subject) {
        byte[] random = new byte[48];
        secureRandom.nextBytes(random);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(random);
        redisTemplate.opsForValue().set(PREFIX + token, subject, Duration.ofSeconds(refreshExpirationSeconds));
        return token;
    }

    public Optional<String> subject(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(redisTemplate.opsForValue().get(PREFIX + token));
    }

    public void revoke(String token) {
        if (token != null && !token.isBlank()) {
            redisTemplate.delete(PREFIX + token);
        }
    }

    public long refreshExpirationSeconds() {
        return refreshExpirationSeconds;
    }
}
