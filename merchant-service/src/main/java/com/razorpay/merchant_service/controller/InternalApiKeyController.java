package com.razorpay.merchant_service.controller;

import com.razorpay.common_lib.cache.ApiKeyCacheEntry;
import com.razorpay.common_lib.dto.FindOrCreateCustomerRequest;
import com.razorpay.common_lib.exception.ResourceNotFoundException;
import com.razorpay.merchant_service.entity.ApiKey;
import com.razorpay.merchant_service.repository.ApiKeyRepository;
import com.razorpay.merchant_service.service.ApiKeyService;
import com.razorpay.merchant_service.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/internal/customers")
public class InternalApiKeyController {

    private final ApiKeyRepository apiKeyRepository;

    @GetMapping("/{keyId}")
    public ApiKeyCacheEntry findByKeyId(
                @PathVariable String keyId
    ) {

        ApiKey apiKey = apiKeyRepository.findByKeyId(keyId)
                .orElseThrow(() -> new ResourceNotFoundException("API_KEY", "Api Key not found, keyId: " + keyId));

        return new ApiKeyCacheEntry(
                apiKey.getKeyId(),
                apiKey.getKeySecretHash(),
                apiKey.getPreviousKeySecretHash(),
                apiKey.getGracePeriodExpiresAt(),
                apiKey.getMerchant().getId(),
                apiKey.getEnvironment(),
                apiKey.isEnabled()
        );
    }

}