package com.razorpay.merchant_service.controller;

import com.razorpay.common_lib.dto.FindOrCreateCustomerRequest;
import com.razorpay.common_lib.dto.PaymentSettlementView;
import com.razorpay.merchant_service.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/internal/customers")
public class InternalCustomerController {

    private final CustomerService customerService;

    @GetMapping("/find-or-create")
    public UUID findOrCreate(
            @RequestParam FindOrCreateCustomerRequest request) {

        return customerService.findOrCreate(request.merchantId(), request.email(), request.name(), request.phone());
    }

}