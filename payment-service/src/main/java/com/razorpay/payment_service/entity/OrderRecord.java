package com.razorpay.payment_service.entity;

import com.razorpay.common_lib.entity.BaseEntity;
import com.razorpay.common_lib.entity.Money;
import com.razorpay.common_lib.enums.OrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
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
@Table(
        name = "order_record",
        indexes = {
                @Index(name = "idx_order_id_merchant_id", columnList = "id, merchant_id"),
                @Index(name = "idx_order_merchant_id", columnList = "merchant_id"),
                @Index(name = "idx_order_merchant_receipt", columnList = "merchant_id, receipt", unique = true)
        }
)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@Schema(
        name = "OrderRecord",
        description = "Represents a merchant order created to collect a fixed amount from a customer. Payments are attempted against an order."
)
public class OrderRecord extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Schema(
            description = "Unique identifier of the order",
            example = "550e8400-e29b-41d4-a716-446655440000",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    UUID id;

    @NotNull
    @Column(name = "merchant_id", nullable = false, updatable = false)
    @Schema(
            description = "Unique identifier of the merchant who owns the order",
            example = "550e8400-e29b-41d4-a716-446655440001",
            requiredMode = Schema.RequiredMode.REQUIRED,
            accessMode = Schema.AccessMode.READ_ONLY
    )
    UUID merchantId;

    @NotNull
    @Column(name = "customer_id")
    @Schema(
            description = "Unique identifier of the customer associated with the order",
            example = "550e8400-e29b-41d4-a716-446655440002",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    UUID customerId;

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
            description = "Order amount represented in minor currency units along with its ISO-4217 currency",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    Money amount;

    @Size(max = 40)
    @Column(length = 40, updatable = false)
    @Schema(
            description = "Optional merchant-defined reference, such as an invoice number. Unique per merchant when present.",
            example = "INV-2027-001",
            maxLength = 40
    )
    String receipt;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "order_status", nullable = false, length = 20)
    @Builder.Default
    @Schema(
            description = "Current lifecycle status of the order",
            example = "CREATED",
            allowableValues = {"CREATED", "ATTEMPTED", "PAID", "EXPIRED", "CANCELLED"},
            requiredMode = Schema.RequiredMode.REQUIRED,
            accessMode = Schema.AccessMode.READ_ONLY
    )
    OrderStatus orderStatus = OrderStatus.CREATED;

    @Min(0)
    @Column(nullable = false)
    @Builder.Default
    @Schema(
            description = "Number of payment attempts made against this order",
            example = "0",
            minimum = "0",
            defaultValue = "0",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    int attempts = 0;

    @Size(max = 15)
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    @Schema(
            description = "Optional merchant-defined metadata. Supports up to 15 key-value pairs, with keys up to 64 characters and values up to 256 characters.",
            example = "{\"source\":\"website\",\"invoice\":\"INV-2027-001\"}"
    )
    Map<String, Object> notes;

    @NotNull
    @Column(name = "expires_at", nullable = false)
    @Schema(
            description = "Timestamp after which the order can no longer be paid",
            example = "2027-01-03T12:30:00Z",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    Instant expiresAt;

    @Schema(
            description = "Determines whether a payment can be started for this order at the supplied instant"
    )
    public boolean isPayableAt(Instant now) {
        return (orderStatus == OrderStatus.CREATED || orderStatus == OrderStatus.ATTEMPTED)
                && now.isBefore(expiresAt);
    }
}