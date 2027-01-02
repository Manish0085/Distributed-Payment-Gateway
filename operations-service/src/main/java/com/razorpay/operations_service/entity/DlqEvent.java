package com.razorpay.operations_service.entity;

import com.razorpay.common_lib.entity.BaseEntity;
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
@Table(name = "dlq_event")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@Schema(
        name = "DlqEvent",
        description = "Represents a dead-letter queue event containing a failed webhook event and its processing details"
)
public class DlqEvent extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Schema(
            description = "Unique identifier of the dead-letter queue event",
            example = "550e8400-e29b-41d4-a716-446655440000",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    UUID id;

    @Column(name = "merchant_id", nullable = false)
    @Schema(
            description = "Unique identifier of the merchant associated with the failed event",
            example = "550e8400-e29b-41d4-a716-446655440001",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    UUID merchantId;

    @OneToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "webhook_event")
    @Schema(
            description = "Webhook event associated with this dead-letter queue entry",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    WebhookEvent webhookEvent;

    @Column(length = 1000)
    @Schema(
            description = "Final error message explaining why webhook processing failed",
            example = "Webhook delivery failed after maximum retry attempts",
            maxLength = 1000
    )
    String finalError;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "json")
    @Schema(
            description = "JSON payload of the failed webhook event",
            example = "{\"event\":\"payment.failed\",\"paymentId\":\"pay_12345\"}",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    Map<String, Object> payload;

    @Schema(
            description = "Timestamp when the event was moved to the dead-letter queue",
            example = "2026-12-31T10:15:30Z",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    Instant movedAt;

    @Schema(
            description = "Timestamp when the dead-letter event was successfully replayed",
            example = "2026-12-31T10:30:00Z",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    Instant replayedAt;
}