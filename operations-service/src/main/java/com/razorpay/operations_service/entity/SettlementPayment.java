package com.razorpay.operations_service.entity;

import com.razorpay.common_lib.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.UUID;

@Entity
@Table(name = "settlement_payment")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@Schema(
        name = "SettlementPayment",
        description = "Represents the association between a settlement and its related payment"
)
public class SettlementPayment extends BaseEntity {

    @EmbeddedId
    @Schema(
            description = "Composite identifier containing the settlement and payment identifiers",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    SettlementPaymentId id;

    @MapsId(value = "settlementId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "settlement_id", nullable = false)
    @Schema(
            description = "Settlement associated with this payment",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    Settlement settlement;

}