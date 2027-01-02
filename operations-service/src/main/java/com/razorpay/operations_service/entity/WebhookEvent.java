package com.razorpay.operations_service.entity;

import com.razorpay.common_lib.entity.BaseEntity;
import com.razorpay.common_lib.enums.WebhookEventStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "webhookEvent")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@Schema(
        name = "WebhookEvent",
        description = "Represents a webhook event generated for a merchant and tracks its delivery and retry status"
)
public class WebhookEvent extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Schema(
            description = "Unique identifier of the webhook event",
            example = "550e8400-e29b-41d4-a716-446655440000",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    UUID id;

    @Column(nullable = false)
    @Schema(
            description = "Unique identifier of the merchant receiving the webhook",
            example = "550e8400-e29b-41d4-a716-446655440001",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    UUID merchantId;

    @Column(nullable = false, length = 100)
    @Schema(
            description = "Type of event that triggered the webhook notification",
            example = "payment.success",
            maxLength = 100,
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    String eventType;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "json")
    @Schema(
            description = "JSON payload containing the event details",
            example = "{\"paymentId\":\"pay_12345\",\"status\":\"SUCCESS\",\"amount\":1500}",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    Map<String, Object> payload;

    @Column(nullable = false)
    @Schema(
            description = "Webhook endpoint URL where the event notification is delivered",
            example = "https://example.com/webhooks",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    String targetUrl;

    @Column(nullable = false)
    @Schema(
            description = "Cryptographic signature used to verify the authenticity of the webhook payload",
            example = "sha256=abcdef1234567890",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    String signature;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Schema(
            description = "Current delivery status of the webhook event",
            example = "PENDING",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    WebhookEventStatus status;

    @Column(nullable = false)
    @Builder.Default
    @Schema(
            description = "Number of delivery attempts made for this webhook event",
            example = "0",
            defaultValue = "0",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    Integer attempts = 0;

    @Schema(
            description = "Scheduled timestamp for the next delivery retry",
            example = "2027-01-03T10:30:00Z",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    Instant nextRetryAt;

    @Schema(
            description = "Timestamp of the most recent delivery attempt",
            example = "2027-01-03T10:15:00Z",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    Instant lastAttemptAt;

    @Schema(
            description = "HTTP response status code received from the webhook endpoint",
            example = "200",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    Integer lastResponseCode;

    @Column(length = 1000)
    @Schema(
            description = "Response body received from the webhook endpoint during the last delivery attempt",
            example = "{\"received\":true}",
            maxLength = 1000,
            accessMode = Schema.AccessMode.READ_ONLY
    )
    String lastResponseBody;

    @Schema(
            description = "Timestamp when the webhook event was successfully delivered",
            example = "2027-01-03T10:15:05Z",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    Instant deliveredAt;
}