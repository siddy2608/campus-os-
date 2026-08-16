package com.campusos.config.security;

import com.campusos.common.response.ApiResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Duration;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * IP-based rate limiter using Redis as the shared counter store.
 *
 * <p>Redis INCR + EXPIRE gives atomic, cluster-safe counting that works correctly
 * across multiple app replicas.  If Redis is unavailable the filter fails-open
 * (allows the request) so a Redis outage doesn't take down the API.
 *
 * <p>Two separate windows are maintained:
 * <ul>
 *   <li><b>Auth endpoints</b> ({@code /api/auth/*}) — tight limit (5 req / 15 min by default)</li>
 *   <li><b>API endpoints</b> (everything else under {@code /api/}) — relaxed limit (120 req / 60 s)</li>
 * </ul>
 */
@Slf4j
@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private static final String RL_PREFIX = "rl:";

    private final ObjectMapper objectMapper;
    private final StringRedisTemplate redisTemplate;
    private final int authCapacity;
    private final long authWindowSeconds;
    private final int apiCapacity;
    private final long apiWindowSeconds;

    public RateLimitFilter(
            ObjectMapper objectMapper,
            StringRedisTemplate redisTemplate,
            @Value("${campusos.rate-limit.auth-capacity}") int authCapacity,
            @Value("${campusos.rate-limit.auth-window-seconds}") long authWindowSeconds,
            @Value("${campusos.rate-limit.api-capacity}") int apiCapacity,
            @Value("${campusos.rate-limit.api-window-seconds}") long apiWindowSeconds) {
        this.objectMapper       = objectMapper;
        this.redisTemplate      = redisTemplate;
        this.authCapacity       = authCapacity;
        this.authWindowSeconds  = authWindowSeconds;
        this.apiCapacity        = apiCapacity;
        this.apiWindowSeconds   = apiWindowSeconds;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String uri = request.getRequestURI();
        if (!uri.startsWith("/api/")) {
            filterChain.doFilter(request, response);
            return;
        }

        boolean authEndpoint   = uri.startsWith("/api/auth/");
        int     capacity       = authEndpoint ? authCapacity  : apiCapacity;
        long    windowSeconds  = authEndpoint ? authWindowSeconds : apiWindowSeconds;
        String  bucket         = RL_PREFIX + (authEndpoint ? "auth:" : "api:") + clientIp(request);

        try {
            Long count = redisTemplate.opsForValue().increment(bucket);
            if (count != null && count == 1L) {
                // First request in this window — set TTL atomically
                redisTemplate.expire(bucket, Duration.ofSeconds(windowSeconds));
            }

            if (count != null && count > capacity) {
                Long ttl = redisTemplate.getExpire(bucket);
                long retryAfter = ttl != null && ttl > 0 ? ttl : windowSeconds;

                response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                response.setHeader("Retry-After", Long.toString(retryAfter));
                response.setContentType("application/json");
                objectMapper.writeValue(response.getWriter(),
                        ApiResponse.failure("Too many requests", "RATE_LIMIT_001", null, uri));
                return;
            }
        } catch (Exception ex) {
            // Fail-open: if Redis is unavailable, let the request through rather
            // than making a Redis outage appear as a 429 to all clients.
            log.warn("Rate-limit Redis check failed for {}: {} — allowing request through", bucket, ex.getMessage());
        }

        filterChain.doFilter(request, response);
    }

    private String clientIp(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-Forwarded-For");
        return forwardedFor == null || forwardedFor.isBlank()
                ? request.getRemoteAddr()
                : forwardedFor.split(",")[0].trim();
    }
}
