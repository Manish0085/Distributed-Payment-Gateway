package com.razorpay.vault_service.entity;

import com.razorpay.common_lib.entity.BaseEntity;
import com.razorpay.common_lib.enums.CardBrand;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "vault_card")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString(exclude = {"encryptedPan", "encryptedDek", "fingerprint", "cardHolderName"})
@FieldDefaults(level = AccessLevel.PRIVATE)
@Schema(
        name = "VaultCard",
        description = "Represents a securely stored payment card with envelope-encrypted card data"
)
public class VaultCard extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Schema(
            description = "Unique identifier of the stored card",
            example = "550e8400-e29b-41d4-a716-446655440000",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    UUID id;

    @NotBlank
    @Pattern(regexp = "^tok_[A-Za-z0-9]{20,32}$")
    @Column(nullable = false, updatable = false, unique = true, length = 40)
    @Schema(
            description = "Public card reference provided to merchants instead of exposing card details",
            example = "tok_AbC1234567890DefGhIjK",
            maxLength = 40,
            requiredMode = Schema.RequiredMode.REQUIRED,
            accessMode = Schema.AccessMode.READ_ONLY
    )
    String token;

    @Pattern(regexp = "^[0-9a-f]{64}$")
    @Column(length = 64)
    @Schema(
            description = "HMAC-SHA256 fingerprint of the PAN, used for duplicate-card detection. Never expose this value through public APIs.",
            accessMode = Schema.AccessMode.WRITE_ONLY,
            hidden = true
    )
    String fingerprint;

    @NotBlank
    @Pattern(regexp = "^[0-9]{4}$")
    @Column(name = "last_four", nullable = false, updatable = false, length = 4)
    @Schema(
            description = "Last four digits of the card number",
            example = "4242",
            pattern = "^[0-9]{4}$",
            minLength = 4,
            maxLength = 4,
            requiredMode = Schema.RequiredMode.REQUIRED,
            accessMode = Schema.AccessMode.READ_ONLY
    )
    String lastFour;

    @NotBlank
    @Pattern(regexp = "^([0-9]{6}|[0-9]{8})$")
    @Column(nullable = false, updatable = false, length = 8)
    @Schema(
            description = "First 6 or 8 digits of the card number (Bank Identification Number)",
            example = "424242",
            requiredMode = Schema.RequiredMode.REQUIRED,
            accessMode = Schema.AccessMode.WRITE_ONLY,
            hidden = true
    )
    String bin;

    @Column(name = "encrypted_pan", columnDefinition = "bytea")
    @Schema(
            description = "Envelope-encrypted PAN containing IV, ciphertext and authentication tag. Null after crypto-shredding.",
            hidden = true
    )
    byte[] encryptedPan;

    @Column(name = "encrypted_dek", columnDefinition = "bytea")
    @Schema(
            description = "Data encryption key wrapped by the KMS-managed key. Null after crypto-shredding.",
            hidden = true
    )
    byte[] encryptedDek;

    @Size(max = 200)
    @Column(name = "kek_key_id", length = 200)
    @Schema(
            description = "Identifier or version of the KMS key used to wrap the data encryption key",
            maxLength = 200,
            hidden = true
    )
    String kekKeyId;

    @NotNull
    @Column(nullable = false, updatable = false, length = 20)
    @Enumerated(EnumType.STRING)
    @Schema(
            description = "Card network or brand",
            example = "VISA",
            requiredMode = Schema.RequiredMode.REQUIRED,
            accessMode = Schema.AccessMode.READ_ONLY
    )
    CardBrand brand;

    @NotNull
    @Min(1)
    @Max(12)
    @Column(name = "expiry_month", nullable = false)
    @Schema(
            description = "Card expiry month",
            example = "12",
            minimum = "1",
            maximum = "12",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    Integer expiryMonth;

    @NotNull
    @Min(2000)
    @Max(2099)
    @Column(name = "expiry_year", nullable = false)
    @Schema(
            description = "Four-digit card expiry year",
            example = "2029",
            minimum = "2000",
            maximum = "2099",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    Integer expiryYear;

    @Size(max = 100)
    @Column(name = "card_holder_name", length = 100)
    @Schema(
            description = "Name printed on the card. Contains personally identifiable information.",
            example = "JOHN DOE",
            maxLength = 100,
            accessMode = Schema.AccessMode.WRITE_ONLY
    )
    String cardHolderName;

    @Column(name = "deleted_at")
    @Schema(
            description = "Timestamp when the card was crypto-shredded. Null while the card remains active.",
            example = "2027-01-03T11:30:00Z",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    Instant deletedAt;

    @AssertTrue(message = "Live cards need PAN, DEK, KEK id and fingerprint; deleted cards must have none")
    @Schema(hidden = true)
    private boolean isSecretLifecycleConsistent() {
        boolean hasAll = encryptedPan != null && encryptedPan.length > 0
                && encryptedDek != null && encryptedDek.length > 0
                && kekKeyId != null && !kekKeyId.isBlank()
                && fingerprint != null;

        boolean hasNone = encryptedPan == null && encryptedDek == null
                && kekKeyId == null && fingerprint == null;

        return deletedAt == null ? hasAll : hasNone;
    }

    @PrePersist
    @PreUpdate
    void normalize() {
        if (cardHolderName != null) {
            cardHolderName = cardHolderName.trim();
            if (cardHolderName.isEmpty()) {
                cardHolderName = null;
            }
        }
    }
}