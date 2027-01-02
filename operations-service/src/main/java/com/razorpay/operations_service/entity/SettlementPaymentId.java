package com.razorpay.operations_service.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Embeddable;
import lombok.*;

import java.util.UUID;

@Embeddable
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@EqualsAndHashCode
@Schema(
        name = "SettlementPaymentId",
        description = "Composite identifier for the settlement-payment association"
)
public class SettlementPaymentId {

    @Schema(
            description = "Unique identifier of the settlement",
            example = "550e8400-e29b-41d4-a716-446655440000",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    UUID settlementId;

    @Schema(
            description = "Unique identifier of the payment",
            example = "550e8400-e29b-41d4-a716-446655440001",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    UUID paymentId;
}