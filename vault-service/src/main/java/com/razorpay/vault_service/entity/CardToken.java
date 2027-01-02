package com.razorpay.vault_service.entity;

import com.razorpay.common_lib.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "card_token")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString(exclude = {"vaultCard"})
@FieldDefaults(level = AccessLevel.PRIVATE)
@Schema(
        name = "CardToken",
        description = "Represents a merchant-scoped token used to reference a securely stored payment card"
)
public class CardToken extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Schema(
            description = "Unique identifier of the card token",
            example = "550e8400-e29b-41d4-a716-446655440000",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    UUID id;

    @NotNull
    @Column(name = "merchant_id", nullable = false, updatable = false)
    @Schema(
            description = "Identifier of the merchant that owns this card token",
            example = "550e8400-e29b-41d4-a716-446655440001",
            requiredMode = Schema.RequiredMode.REQUIRED,
            accessMode = Schema.AccessMode.READ_ONLY
    )
    UUID merchantId;

    @Column(nullable = false, unique = true, length = 50)
    @Schema(
            description = "Unique token generated for securely referencing the stored card",
            example = "tok_7f8a9b2c3d4e5f",
            maxLength = 50,
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    String token;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vault_card_id", nullable = false)
    @Schema(
            description = "Stored card associated with this token",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    VaultCard vaultCard;

    @Schema(
            description = "Identifier of the customer associated with the token",
            example = "550e8400-e29b-41d4-a716-446655440002"
    )
    UUID customer;

    @Schema(
            description = "Timestamp when the token was revoked. Null indicates that the token has not been revoked.",
            example = "2027-01-03T11:30:00Z",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    Instant revokedAt;
}