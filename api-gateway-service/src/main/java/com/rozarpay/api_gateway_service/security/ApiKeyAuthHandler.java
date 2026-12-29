package com.rozarpay.api_gateway_service.security;

import com.razorpay.common_lib.cache.ApiKeyCache;
import com.razorpay.common_lib.cache.ApiKeyCacheEntry;
import com.razorpay.common_lib.exception.RateLimitException;
import com.razorpay.common_lib.ratelimit.RateLimitResult;
import com.razorpay.common_lib.ratelimit.RateLimiter;
import com.rozarpay.api_gateway_service.client.ApiKeyLookupClient;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.coyote.BadRequestException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class ApiKeyAuthHandler {

//    app:
//    rate-limit:
//    method: fixed
//    use-case:
//    api-key:
//    request-per-minute: 2
    @Value("app.rate-limit.use-case.api-key.request-per-minute:60")
    int requestPerMinute;

    static String BASIC_PREFIX = "Basic ";
    BCryptPasswordEncoder BCRYPT = new BCryptPasswordEncoder();

    ApiKeyCache apiKeyCache;
    ApiKeyLookupClient apiKeyLookupClient;
    RateLimiter rateLimiter;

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


    private boolean secretMatches(String rawSecret, ApiKeyCacheEntry apiKey) {
        if (BCRYPT.matches(rawSecret, apiKey.keySecretHash())){
            return true;
        }


        return apiKey.isGracePeriodExpiresAt() &&
                apiKey.previousKeySecretHash() != null
                && BCRYPT.matches(rawSecret, apiKey.previousKeySecretHash());
    }

    private String[] decodeBasic(String header) {
        String encoded = header.substring(BASIC_PREFIX.length());
        String decoded = new String(Base64.getDecoder().decode(encoded), StandardCharsets.UTF_8);
        int colon = decoded.indexOf(":");
        if (colon < 1) return null;
        return new String[]{decoded.substring(0, colon), decoded.substring(colon+1)};
    }
}
