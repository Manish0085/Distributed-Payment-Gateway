package com.razorpay.operations_service.entity;

import com.razorpay.common_lib.entity.BaseEntity;
import com.razorpay.common_lib.entity.Money;
import com.razorpay.common_lib.enums.SettlementStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "settlement")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@Schema(
        name = "Settlement",
        description = "Represents a merchant settlement containing gross amount, deductions, fees, and net payable amount"
)
public class Settlement extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Schema(
            description = "Unique identifier of the settlement",
            example = "550e8400-e29b-41d4-a716-446655440000",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    UUID id;

    @Schema(
            description = "Unique identifier of the merchant receiving the settlement",
            example = "550e8400-e29b-41d4-a716-446655440001",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    UUID merchantId;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "amount", column = @Column(name = "gross_amount_units", nullable = false)),
            @AttributeOverride(name = "currency", column = @Column(name = "gross_amount_currency", nullable = false))
    })
    @Schema(
            description = "Total payment amount collected before refunds, fees, and taxes",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    Money grossAmount;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "amount", column = @Column(name = "refund_amount_units", nullable = false)),
            @AttributeOverride(name = "currency", column = @Column(name = "refund_amount_currency", nullable = false))
    })
    @Schema(
            description = "Total refund amount deducted from the settlement",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    Money refundAmount;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "amount", column = @Column(name = "fee_amount_units", nullable = false)),
            @AttributeOverride(name = "currency", column = @Column(name = "fee_amount_currency", nullable = false))
    })
    @Schema(
            description = "Total processing fees charged for the transactions",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    Money feeAmount;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "amount", column = @Column(name = "gst_amount_units", nullable = false)),
            @AttributeOverride(name = "currency", column = @Column(name = "gst_amount_currency", nullable = false))
    })
    @Schema(
            description = "GST applicable on the processing fees",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    Money gstAmount;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "amount", column = @Column(name = "net_amount_units", nullable = false)),
            @AttributeOverride(name = "currency", column = @Column(name = "net_amount_currency", nullable = false))
    })
    @Schema(
            description = "Final amount payable to the merchant after deductions",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    Money netAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    @Schema(
            description = "Current processing status of the settlement",
            example = "PROCESSED",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    SettlementStatus status;

    @Column(nullable = false, length = 50)
    @Schema(
            description = "Reference number provided by the bank for the settlement transfer",
            example = "UTR123456789012",
            maxLength = 50,
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    String bankReference;

    @Schema(
            description = "Timestamp when the settlement was processed",
            example = "2027-01-03T10:30:00Z",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    Instant processedAt;

    @Schema(
            description = "Reason for settlement failure, if applicable",
            example = "Beneficiary bank account validation failed",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    String failureReason;
}