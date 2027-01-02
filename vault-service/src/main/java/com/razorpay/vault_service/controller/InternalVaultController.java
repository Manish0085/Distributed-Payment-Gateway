package com.razorpay.vault_service.controller;

import com.razorpay.common_lib.dto.PaymentProcessorResponse;
import com.razorpay.common_lib.dto.VaultChargeRequest;
import com.razorpay.vault_service.service.VaultService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/vault")
@RequiredArgsConstructor
@Tag(
        name = "Internal Vault",
        description = "Internal APIs for securely processing payment charges through the vault service"
)
public class InternalVaultController {

    private final VaultService vaultService;

    @PostMapping("/charge")
    @Operation(
            summary = "Process a payment charge",
            description = "Processes a payment using the vaulted payment token and returns the payment processor response."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Payment charge processed successfully",
                    content = @Content(
                            schema = @Schema(implementation = PaymentProcessorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid charge request",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized service request",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal vault processing error",
                    content = @Content
            )
    })
    public PaymentProcessorResponse charge(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Payment details and vaulted token required to process the charge",
                    required = true,
                    content = @Content(
                            schema = @Schema(implementation = VaultChargeRequest.class)
                    )
            )
            @org.springframework.web.bind.annotation.RequestBody VaultChargeRequest request
    ) {
        return vaultService.charge(
                request.paymentId(),
                request.token(),
                request.money(),
                request.methodDetails()
        );
    }
}