package com.razorpay.vault_service.controller;

import com.razorpay.common_lib.dto.PaymentProcessorResponse;
import com.razorpay.common_lib.dto.VaultChargeRequest;
import com.razorpay.vault_service.service.VaultService;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/vault")
@RequiredArgsConstructor
public class InternalVaultController {

    private final VaultService vaultService;

    @PostMapping("/charge")
    public PaymentProcessorResponse charge(@RequestBody VaultChargeRequest request) {
        return vaultService.charge(
                request.paymentId(),
                request.token(),
                request.money(),
                request.methodDetails()
        );
    }
}
