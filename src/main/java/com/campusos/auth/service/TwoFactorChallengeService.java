package com.campusos.auth.service;

import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;
import java.util.Optional;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class TwoFactorChallengeService {

    private static final String PREFIX = "auth:2fa:";
    private final SecureRandom secureRandom = new SecureRandom();
    private final StringRedisTemplate redisTemplate;

    public TwoFactorChallengeService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public String issue(String email) {
        byte[] random = new byte[32];
        secureRandom.nextBytes(random);
        String challengeId = Base64.getUrlEncoder().withoutPadding().encodeToString(random);
        redisTemplate.opsForValue().set(PREFIX + challengeId, email, Duration.ofMinutes(5));
        return challengeId;
    }

    public Optional<String> consume(String challengeId) {
        String key = PREFIX + challengeId;
        String email = redisTemplate.opsForValue().get(key);
        if (email != null) {
            redisTemplate.delete(key);
        }
        return Optional.ofNullable(email);
    }
}
