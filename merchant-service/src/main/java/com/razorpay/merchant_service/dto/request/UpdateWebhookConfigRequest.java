package com.razorpay.merchant_service.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@RequiredArgsConstructor
@AllArgsConstructor
@Builder
@Schema(
        name = "UpdateWebhookConfigRequest",
        description = "Request payload for updating merchant webhook configuration"
)
public class UpdateWebhookConfigRequest {

    @NotBlank(message = "Webhook URL is required")
    @Size(max = 500)
    @Pattern(
            regexp = "^https?://.+",
            message = "Webhook URL must be a valid http(s) URL"
    )
    @Schema(
            description = "Webhook endpoint URL where event notifications will be delivered",
            example = "https://example.com/webhook",
            requiredMode = Schema.RequiredMode.REQUIRED,
            maxLength = 500
    )
    private String targetUrl;

    @Size(max = 1000)
    @Schema(
            description = "Comma-separated list of event types for which webhook notifications should be triggered",
            example = "payment.success,payment.failed",
            maxLength = 1000,
            requiredMode = Schema.RequiredMode.NOT_REQUIRED
    )
    private String eventTypes;
}