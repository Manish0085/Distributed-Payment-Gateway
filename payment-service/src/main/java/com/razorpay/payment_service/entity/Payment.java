package com.razorpay.payment_service.entity;

import com.razorpay.common_lib.entity.BaseEntity;
import com.razorpay.common_lib.entity.Money;
import com.razorpay.common_lib.enums.PaymentMethod;
import com.razorpay.common_lib.enums.PaymentStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(
        name = "payment",
        indexes = {
                @Index(name = "idx_payment_order_id", columnList = "order_id"),
                @Index(name = "idx_payment_merchant_id", columnList = "merchant_id"),
                @Index(name = "idx_payment_merchant_idempotency", columnList = "merchant_id, idempotency_key", unique = true)
        }
)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString(exclude = {"order", "methodDetails"})
@FieldDefaults(level = AccessLevel.PRIVATE)
@Schema(
        name = "Payment",
        description = "Represents a payment attempt against an order. An order can have multiple payment attempts, including failed and successful attempts."
)
public class Payment extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Schema(
            description = "Unique identifier of the payment",
            example = "550e8400-e29b-41d4-a716-446655440000",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    UUID id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false, updatable = false)
    @Schema(
            description = "Order against which this payment attempt was created",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    OrderRecord order;

    @NotNull
    @Column(name = "merchant_id", nullable = false, updatable = false)
    @Schema(
            description = "Unique identifier of the merchant associated with the payment",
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
            description = "Payment amount in minor currency units and its ISO-4217 currency",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    Money amount;

    @Min(0)
    @Column(name = "amount_refunded", nullable = false)
    @Builder.Default
    @Schema(
            description = "Total amount refunded so far in minor currency units",
            example = "0",
            minimum = "0",
            defaultValue = "0",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    long amountRefunded = 0L;

    @NotBlank
    @Size(max = 64)
    @Column(name = "idempotency_key", nullable = false, updatable = false, length = 64)
    @Schema(
            description = "Client-provided unique key used to prevent duplicate payment creation during retries",
            example = "order_123_payment_attempt_1",
            maxLength = 64,
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    String idempotencyKey;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false, length = 25)
    @Builder.Default
    @Schema(
            description = "Current lifecycle status of the payment",
            example = "CREATED",
            requiredMode = Schema.RequiredMode.REQUIRED,
            accessMode = Schema.AccessMode.READ_ONLY
    )
    PaymentStatus paymentStatus = PaymentStatus.CREATED;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false, length = 20)
    @Schema(
            description = "Payment method selected for the transaction",
            example = "CARD",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    PaymentMethod method;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "method_details", columnDefinition = "jsonb")
    @Schema(
            description = "Safe payment method descriptors such as token, last four digits, card network, masked VPA, or bank code. Must never contain raw card or PIN data.",
            example = "{\"last4\":\"4242\",\"network\":\"VISA\",\"type\":\"CREDIT\"}"
    )
    Map<String, Object> methodDetails;

    @Size(max = 64)
    @Column(name = "bank_reference", length = 64)
    @Schema(
            description = "Transaction reference returned by the bank or acquirer, such as RRN, ARN, or UPI transaction ID",
            example = "123456789012",
            maxLength = 64,
            accessMode = Schema.AccessMode.READ_ONLY
    )
    String bankReference;

    @Size(max = 64)
    @Column(name = "processor_reference", length = 64)
    @Schema(
            description = "Unique transaction reference generated by the payment processor",
            example = "proc_123456789",
            maxLength = 64,
            accessMode = Schema.AccessMode.READ_ONLY
    )
    String processorReference;

    @Size(max = 50)
    @Column(name = "error_code", length = 50)
    @Schema(
            description = "Error code returned when the payment fails",
            example = "PAYMENT_DECLINED",
            maxLength = 50,
            accessMode = Schema.AccessMode.READ_ONLY
    )
    String errorCode;

    @Size(max = 500)
    @Column(name = "error_description", length = 500)
    @Schema(
            description = "Description of the payment failure",
            example = "The transaction was declined by the issuing bank",
            maxLength = 500,
            accessMode = Schema.AccessMode.READ_ONLY
    )
    String errorDescription;

    @Column(name = "authorized_at")
    @Schema(
            description = "Timestamp when the payment was authorized",
            example = "2027-01-03T10:15:00Z",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    Instant authorizedAt;

    @Column(name = "captured_at")
    @Schema(
            description = "Timestamp when the payment was successfully captured",
            example = "2027-01-03T10:16:00Z",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    Instant capturedAt;

    @Column(name = "failed_at")
    @Schema(
            description = "Timestamp when the payment failed",
            example = "2027-01-03T10:17:00Z",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    Instant failedAt;

    @Column(name = "refunded_at")
    @Schema(
            description = "Timestamp when the payment became fully refunded",
            example = "2027-01-03T11:00:00Z",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    Instant refundedAt;

    @Column(name = "settled_at")
    @Schema(
            description = "Timestamp when the payment was included in a merchant settlement",
            example = "2027-01-04T09:00:00Z",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    Instant settledAt;

    @AssertTrue(message = "amountRefunded cannot exceed the payment amount")
    @Schema(hidden = true)
    private boolean isRefundWithinAmount() {
        return amount == null || amountRefunded <= amount.getAmount();
    }

    @AssertTrue(message = "FAILED payments require errorCode and failedAt")
    @Schema(hidden = true)
    private boolean isFailureDetailsPresent() {
        return paymentStatus != PaymentStatus.FAILED || (errorCode != null && failedAt != null);
    }

    @PrePersist
    @PreUpdate
    void normalize() {
        if (idempotencyKey != null) idempotencyKey = idempotencyKey.trim();
        if (bankReference != null && bankReference.isBlank()) bankReference = null;
    }
}