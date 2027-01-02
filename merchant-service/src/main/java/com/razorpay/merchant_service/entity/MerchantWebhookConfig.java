package com.razorpay.merchant_service.entity;

import com.razorpay.common_lib.entity.BaseEntity;
import com.razorpay.common_lib.enums.Environment;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

@Entity
@Table(
        name = "merchant_webhook_config",
        indexes = {
                @Index(name = "idx_webhook_merchant_id", columnList = "merchant_id, enabled")
        }
)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString(exclude = {"merchant", "webhookSecretHash"})
@FieldDefaults(level = AccessLevel.PRIVATE)
@Schema(
        name = "MerchantWebhookConfig",
        description = "Merchant webhook configuration containing the endpoint URL, subscribed events, environment and delivery status."
)
public class MerchantWebhookConfig extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Schema(
            description = "Unique identifier of the merchant webhook configuration.",
            example = "550e8400-e29b-41d4-a716-446655440000"
    )
    UUID id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "merchant_id", nullable = false, updatable = false)
    @Schema(
            description = "Merchant that owns this webhook configuration.",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    Merchant merchant;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false, length = 10)
    @Schema(
            description = "Environment for which webhook events are delivered.",
            example = "LIVE",
            allowableValues = {"TEST", "LIVE"},
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    Environment environment;

    @NotBlank
    @Size(max = 500)
    @Column(name = "target_url", nullable = false, length = 500)
    @Schema(
            description = "HTTP endpoint URL that receives webhook event notifications. LIVE endpoints must use HTTPS.",
            example = "https://example.com/webhooks/payment",
            maxLength = 500,
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    String targetUrl;

    @NotBlank
    @Size(max = 255)
    @Column(name = "webhook_secret_encrypted", nullable = false, length = 255)
    @Schema(
            description = "Encrypted webhook signing secret used for HMAC-SHA256 signature generation. The encrypted value must never be exposed through public APIs.",
            accessMode = Schema.AccessMode.WRITE_ONLY,
            maxLength = 255
    )
    String webhookSecretHash;

    @NotEmpty
    @Size(max = 20)
    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "events", nullable = false, columnDefinition = "text[]")
    @Schema(
            description = "Subscribed webhook event types. Supports up to 20 event entries.",
            example = "payment.captured,payment.failed",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    String eventType;

    @Column(nullable = false)
    @Builder.Default
    @Schema(
            description = "Indicates whether the webhook configuration is enabled and eligible for event delivery.",
            example = "true"
    )
    boolean enabled = true;

    @Schema(
            description = "Checks whether the webhook configuration is subscribed to the specified event type.",
            example = "true",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    public boolean isSubscribedTo(String eventType) {
        if (eventType == null || eventType.isBlank()) {
            return true;
        }

        for (String type : eventType.split(",")) {
            String trimmed = type.trim();
            if (trimmed.equalsIgnoreCase("ALL")
                    || trimmed.equalsIgnoreCase(eventType)) {
                return true;
            }
        }
        return false;
    }
}