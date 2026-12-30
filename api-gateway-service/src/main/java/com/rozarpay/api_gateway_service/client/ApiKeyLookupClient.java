package com.rozarpay.api_gateway_service.client;

import com.razorpay.common_lib.cache.ApiKeyCacheEntry;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "merchant-service", path = "/internal/api-keys", url = "${MERCHANT_SERVICE_URI}")
public class ApiKeyLookupClient {


    @GetMapping("/{keyId}")
    public ApiKeyCacheEntry findById(@PathVariable String keyId) {
        return null;
    }
}
