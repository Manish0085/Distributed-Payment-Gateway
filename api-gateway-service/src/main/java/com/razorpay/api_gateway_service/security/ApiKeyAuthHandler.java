package com.razorpay.api_gateway_service.security;

import com.razorpay.common_lib.cache.ApiKeyCache;
import com.razorpay.common_lib.cache.ApiKeyCacheEntry;
import com.razorpay.common_lib.exception.RateLimitException;
import com.razorpay.common_lib.ratelimit.RateLimitResult;
import com.razorpay.common_lib.ratelimit.RateLimiter;
import com.razorpay.api_gateway_service.client.ApiKeyLookupClient;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.Base64;
import java.util.Map;


@Component
@RequiredArgsConstructor
@Slf4j
public class ApiKeyAuthHandler {

//    app:
//    rate-limit:
//    method: fixed
//    use-case:
//    api-key:
//    request-per-minute: 2
    @Value("${app.rate-limit.use-case.api-key.requests-per-minute:60}")
    int requestPerMinute;

    private final static String BASIC_PREFIX = "Basic ";
    private final static String SECRET_VERIFY_PREFIX = "apikey:secret-verified:";
    private final static Duration SECRET_VERIFY_TTL = Duration.ofSeconds(30);
    private final BCryptPasswordEncoder BCRYPT = new BCryptPasswordEncoder();
    private final StringRedisTemplate stringRedisTemplate;

    private final ApiKeyCache apiKeyCache;
    private final ApiKeyLookupClient apiKeyLookupClient;
    private final RateLimiter rateLimiter;

    public Map<String, String> authenticate(String authHeader, HttpServletResponse response) {
        String[] credentials = decodeBasic(authHeader);
        if (credentials == null) {
            throw new GatewayAuthenticationException("Malformed api Key Header");
        }

        String keyId = credentials[0];
        String rawSecret = credentials[1];

        ApiKeyCacheEntry entry = apiKeyCache.get(keyId)
                .orElseGet(() -> loadAndCache(keyId));

        if (entry == null || !entry.enabled() || !secretMatches(rawSecret, entry)) {
            throw new GatewayAuthenticationException("Invalid or missing API Key");
        }

        RateLimitResult rateLimitResult = rateLimiter.check("apiKey:" + keyId, requestPerMinute, 60);
        if (!rateLimitResult.isAllowed()) {
            throw new RateLimitException("Too many request", rateLimitResult.retryAfterSecond());

        }

        response.setHeader("X-RateLimit-Limit", String.valueOf(requestPerMinute));
        response.setHeader("X-RateLimit-Remaining", String.valueOf(rateLimitResult.retryAfterSecond()));

        return Map.of(
            "X-Merchant-Id", entry.merchantId().toString(),
                "X-Environment", entry.environment().name(),
                "X-Key-Id", entry.keyId()
        );
    }

    private ApiKeyCacheEntry loadAndCache(String keyId) {

        try {
            ApiKeyCacheEntry entry = apiKeyLookupClient.findById(keyId);
            apiKeyCache.put(keyId, entry);
            return entry;
        } catch (Exception e) {
            log.warn("Api key lookup failed keyId={}", keyId);
            return null;
        }
    }


    private boolean secretMatches(String rawSecret, ApiKeyCacheEntry entry) {

        String cacheKey = SECRET_VERIFY_PREFIX + entry.keyId() + ":" + entry.keySecretHash() + ":" + sha256(rawSecret);

        try {
            if (Boolean.TRUE.equals(stringRedisTemplate.hasKey(cacheKey))) {
                return true;
            }
        } catch (Exception e) {
            log.warn("Secret verification cache read failed, keyId: {}", entry.keyId());
        }

        boolean matches = BCRYPT.matches(rawSecret, entry.keySecretHash())
                || (entry.isInGracePeriod() &&
                entry.previousKeySecretHash() != null &&
                BCRYPT.matches(rawSecret, entry.previousKeySecretHash()));

        if (matches){
            try {
                stringRedisTemplate.opsForValue().set(cacheKey, "true", SECRET_VERIFY_TTL);
            } catch (Exception e) {
                log.warn("Secret verification cache put failed, keyId={}", entry.keyId());
            }
        }


        return matches;
    }

    public String sha256(String value) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(hash);

        } catch (Exception e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }

    private String[] decodeBasic(String header) {
        String encoded = header.substring(BASIC_PREFIX.length());
        String decoded = new String(Base64.getDecoder().decode(encoded), StandardCharsets.UTF_8);
        int colon = decoded.indexOf(":");
        if (colon < 1) return null;
        return new String[]{decoded.substring(0, colon), decoded.substring(colon+1)};
    }
}
