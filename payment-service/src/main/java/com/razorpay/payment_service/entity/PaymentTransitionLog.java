package com.razorpay.payment_service.entity;

import com.razorpay.common_lib.entity.BaseEntity;
import com.razorpay.common_lib.enums.PaymentActor;
import com.razorpay.common_lib.enums.PaymentEvent;
import com.razorpay.common_lib.enums.PaymentStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.Immutable;

import java.time.Instant;
import java.util.UUID;

@Entity
@Immutable
@Table(
        name = "payment_transition_log",
        indexes = {
                @Index(name = "idx_payment_transition_log_payment_id", columnList = "payment_id")
        }
)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString(exclude = "payment")
@FieldDefaults(level = AccessLevel.PRIVATE)
@Schema(
        name = "PaymentTransitionLog",
        description = "Append-only audit record tracking individual payment status changes and their triggers"
)
public class PaymentTransitionLog extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Schema(
            description = "Unique identifier of the payment transition log",
            example = "550e8400-e29b-41d4-a716-446655440000",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    UUID id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "payment_id",
            nullable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = "fk_ptl_payment")
    )
    @Schema(
            description = "Payment associated with this status transition",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    Payment payment;

    @Enumerated(EnumType.STRING)
    @Column(name = "from_status", updatable = false, length = 25)
    @Schema(
            description = "Payment status before the transition. Null only for the initial creation event.",
            example = "CREATED",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    PaymentStatus fromStatus;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "to_status", nullable = false, updatable = false, length = 25)
    @Schema(
            description = "Payment status after the transition",
            example = "AUTHORIZED",
            requiredMode = Schema.RequiredMode.REQUIRED,
            accessMode = Schema.AccessMode.READ_ONLY
    )
    PaymentStatus toStatus;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "event", nullable = false, updatable = false, length = 30)
    @Schema(
            description = "Event that triggered the payment status transition",
            example = "PAYMENT_AUTHORIZED",
            requiredMode = Schema.RequiredMode.REQUIRED,
            accessMode = Schema.AccessMode.READ_ONLY
    )
    PaymentEvent event;

    @NotBlank
    @Enumerated(EnumType.STRING)
    @Column(name = "actor", nullable = false, updatable = false)
    @Schema(
            description = "Actor responsible for triggering the transition, such as API, webhook, system job, or administrator",
            example = "SYSTEM",
            requiredMode = Schema.RequiredMode.REQUIRED,
            accessMode = Schema.AccessMode.READ_ONLY
    )
    PaymentActor actor;

    @Size(max = 255)
    @Column(name = "reason", updatable = false, length = 255)
    @Schema(
            description = "Short human-readable explanation or error code associated with the transition. Must not contain personally identifiable or cardholder data.",
            example = "Payment authorized successfully",
            maxLength = 255,
            accessMode = Schema.AccessMode.READ_ONLY
    )
    String reason;

    @NotNull
    @Column(name = "occurred_at", nullable = false, updatable = false)
    @Schema(
            description = "Timestamp when the payment status transition occurred",
            example = "2027-01-03T10:30:00Z",
            requiredMode = Schema.RequiredMode.REQUIRED,
            accessMode = Schema.AccessMode.READ_ONLY
    )
    Instant occurredAt;

    @AssertTrue(message = "fromStatus and toStatus must differ")
    @Schema(hidden = true)
    private boolean isActualChange() {
        return fromStatus == null || fromStatus != toStatus;
    }
}