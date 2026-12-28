
package com.razorpay.vault_service.controller;

import com.razorpay.common_lib.context.MerchantContext;
import com.razorpay.vault_service.dto.request.TokenizeRequest;
import com.razorpay.vault_service.dto.response.TokenizeResponse;
import com.razorpay.vault_service.service.VaultService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/vault")
@Validated
@Tag(name = "Vault Management", description = "APIs for securely tokenizing and managing payment instruments")
public class VaultController {

    private final VaultService vaultService;
    private final MerchantContext merchantContext;

    @PostMapping("/tokenize")
    @Operation(
            summary = "Tokenize a payment instrument",
            description = "Securely tokenizes a payment instrument for the authenticated merchant and returns its tokenized representation."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Payment instrument successfully tokenized"),
            @ApiResponse(responseCode = "400", description = "Invalid tokenization request"),
            @ApiResponse(responseCode = "401", description = "Merchant authentication failed"),
            @ApiResponse(responseCode = "404", description = "Merchant or associated resource not found"),
            @ApiResponse(responseCode = "409", description = "Tokenization conflict"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<TokenizeResponse> tokenize(
            @Valid @RequestBody TokenizeRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(vaultService.tokenize(request, merchantContext.getMerchantId()));
    }
}
