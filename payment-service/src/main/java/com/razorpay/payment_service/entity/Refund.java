package com.razorpay.payment_service.entity;

import com.razorpay.common_lib.entity.BaseEntity;
import com.razorpay.common_lib.entity.Money;
import com.razorpay.common_lib.enums.RefundStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "refund")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString(exclude = {"payment", "notes"})
@FieldDefaults(level = AccessLevel.PRIVATE)
@Schema(
        name = "Refund",
        description = "Represents a full or partial refund against a captured payment"
)
public class Refund extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Schema(
            description = "Unique identifier of the refund",
            example = "550e8400-e29b-41d4-a716-446655440000",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    UUID id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "payment_id", nullable = false, updatable = false)
    @Schema(
            description = "Payment against which the refund is initiated",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    Payment payment;

    @NotNull
    @Column(name = "merchant_id", nullable = false, updatable = false)
    @Schema(
            description = "Unique identifier of the merchant associated with the refund",
            example = "550e8400-e29b-41d4-a716-446655440001",
            requiredMode = Schema.RequiredMode.REQUIRED,
            accessMode = Schema.AccessMode.READ_ONLY
    )
    UUID merchantId;

    @Valid
    @NotNull
    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "amount",
                    column = @Column(name = "amount", nullable = false, updatable = false)),
            @AttributeOverride(name = "currency",
                    column = @Column(name = "currency", nullable = false, updatable = false, length = 3))
    })
    @Schema(
            description = "Refund amount in minor currency units and its ISO-4217 currency",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    Money amount;

    @NotBlank
    @Size(max = 64)
    @Column(name = "idempotency_key", nullable = false, updatable = false, length = 64)
    @Schema(
            description = "Client-provided unique key used to prevent duplicate refund creation during retries",
            example = "refund_payment_123_attempt_1",
            maxLength = 64,
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    String idempotencyKey;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    @Schema(
            description = "Current processing status of the refund",
            example = "PENDING",
            allowableValues = {"PENDING", "PROCESSED", "FAILED"},
            requiredMode = Schema.RequiredMode.REQUIRED,
            accessMode = Schema.AccessMode.READ_ONLY
    )
    RefundStatus status = RefundStatus.PENDING;

    @Size(max = 255)
    @Column(length = 255, updatable = false)
    @Schema(
            description = "Merchant-visible reason for initiating the refund. Must not contain personally identifiable information.",
            example = "Customer cancelled the order",
            maxLength = 255
    )
    String reason;

    @Size(max = 64)
    @Column(name = "bank_reference", length = 64)
    @Schema(
            description = "Reference returned by the bank or acquirer, such as ARN or RRN",
            example = "ARN123456789012",
            maxLength = 64,
            accessMode = Schema.AccessMode.READ_ONLY
    )
    String bankReference;

    @Size(max = 50)
    @Column(name = "error_code", length = 50)
    @Schema(
            description = "Error code returned when refund processing fails",
            example = "REFUND_DECLINED",
            maxLength = 50,
            accessMode = Schema.AccessMode.READ_ONLY
    )
    String errorCode;

    @Size(max = 500)
    @Column(name = "error_description", length = 500)
    @Schema(
            description = "Description explaining why the refund failed",
            example = "Refund request was rejected by the bank",
            maxLength = 500,
            accessMode = Schema.AccessMode.READ_ONLY
    )
    String errorDescription;

    @Size(max = 15)
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    @Schema(
            description = "Optional merchant-defined metadata containing up to 15 key-value pairs",
            example = "{\"source\":\"dashboard\",\"reason\":\"customer_request\"}"
    )
    Map<String, String> notes;

    @Column(name = "processed_at")
    @Schema(
            description = "Timestamp when the refund reached a terminal state (PROCESSED or FAILED). Null while pending.",
            example = "2027-01-03T11:30:00Z",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    Instant processedAt;

    @AssertTrue(message = "FAILED refunds require errorCode")
    @Schema(hidden = true)
    private boolean isFailureDetailsPresent() {
        return status != RefundStatus.FAILED || (errorCode != null && !errorCode.isBlank());
    }

    @AssertTrue(message = "PENDING refunds cannot have processedAt")
    @Schema(hidden = true)
    private boolean isPendingConsistent() {
        return status != RefundStatus.PENDING || processedAt == null;
    }
}