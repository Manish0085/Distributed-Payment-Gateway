package com.razorpay.payment_service.controller;

import com.razorpay.common_lib.dto.PaymentSettlementView;
import com.razorpay.payment_service.api.PaymentLookupService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/internal/payments")
@Tag(
        name = "Internal Settlement",
        description = "Internal APIs for retrieving captured payments and updating their settlement status"
)
public class InternalSettlementController {

    private final PaymentLookupService settlementLookupService;

    @GetMapping("/unsettled-captured")
    @Operation(
            summary = "Get unsettled captured payments",
            description = "Retrieves all captured payments for a merchant that have not yet been settled."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Unsettled captured payments retrieved successfully",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            array = @ArraySchema(
                                    schema = @Schema(implementation = PaymentSettlementView.class)
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid or missing merchant ID",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal server error",
                    content = @Content
            )
    })
    public List<PaymentSettlementView> findUnsettledCaptured(
            @Parameter(
                    description = "Unique identifier of the merchant",
                    example = "550e8400-e29b-41d4-a716-446655440000",
                    required = true
            )
            @RequestParam UUID merchantId) {

        return settlementLookupService.findUnsettledCapturedPayments(merchantId);
    }

    @PostMapping("/mark-settled")
    @Operation(
            summary = "Mark payments as settled",
            description = "Updates the settlement status of the provided payment IDs to settled."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Payments marked as settled successfully"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid payment IDs",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal server error",
                    content = @Content
            )
    })
    public void markSettled(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "List of payment IDs to mark as settled",
                    required = true,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            array = @ArraySchema(
                                    schema = @Schema(
                                            type = "string",
                                            format = "uuid",
                                            example = "550e8400-e29b-41d4-a716-446655440001"
                                    )
                            )
                    )
            )
            @RequestBody List<UUID> paymentIds) {

        settlementLookupService.markSettled(paymentIds);
    }
}