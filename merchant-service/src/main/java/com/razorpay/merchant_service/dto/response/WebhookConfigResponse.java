package com.razorpay.merchant_service.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(
        name = "WebhookConfigResponse",
        description = "Response containing merchant webhook configuration details"
)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record WebhookConfigResponse(

        @Schema(
                description = "Unique identifier of the webhook configuration",
                example = "550e8400-e29b-41d4-a716-446655440000"
        )
        UUID id,

        @Schema(
                description = "URL where webhook event notifications are delivered",
                example = "https://example.com/webhook"
        )
        String targetUrl,

        @Schema(
                description = "Secret key used for webhook signature verification",
                example = "whsec_example123"
        )
        String webhookSecret,

        @Schema(
                description = "Indicates whether the webhook configuration is enabled",
                example = "true"
        )
        boolean enabled,

        @Schema(
                description = "Comma-separated list of subscribed webhook event types",
                example = "payment.success,payment.failed"
        )
        String eventTypes

) {
}