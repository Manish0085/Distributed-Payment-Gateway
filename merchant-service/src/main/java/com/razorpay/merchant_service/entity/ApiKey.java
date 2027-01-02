package com.razorpay.merchant_service.entity;

import com.razorpay.common_lib.entity.BaseEntity;
import com.razorpay.common_lib.enums.Environment;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "api_key",
        indexes = {
                @Index(
                        name = "idx_api_key_merchant__env",
                        columnList = "merchant_id, environment, enabled"
                )
        }
)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString(exclude = {"merchant", "keySecretHash"})
@FieldDefaults(level = AccessLevel.PRIVATE)
@Schema(
        name = "ApiKey",
        description = "Merchant API credential entity representing a public key identifier and its associated secret hash for TEST or LIVE environments."
)
public class ApiKey extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Schema(description = "Unique identifier of the API key", example = "550e8400-e29b-41d4-a716-446655440000")
    UUID id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "merchant_id", nullable = false, updatable = false)
    @Schema(description = "Merchant that owns this API credential")
    Merchant merchant;

    @NotBlank
    @Pattern(regexp = "^pg_(test|live)_[A-Za-z0-9]{14,32}$")
    @Column(name = "key_id", nullable = false, updatable = false, unique = true, length = 50)
    @Schema(
            description = "Public API key identifier. Its prefix indicates the environment.",
            example = "pg_test_AbC123xyz45678"
    )
    String keyId;

    @NotBlank
    @Pattern(regexp = "^[0-9a-f]{64}$")
    @Column(name = "key_secret_hash", nullable = false, length = 100)
    @Schema(
            description = "Lowercase hexadecimal SHA-256 hash of the API secret. The raw secret is never stored.",
            example = "a1b2c3d4e5f6789012345678901234567890abcdef1234567890abcdef123456",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    String keySecretHash;

    @NotBlank
    @Pattern(regexp = "^[0-9a-f]{64}$")
    @Column(name = "previous_key_secret_hash", length = 100)
    @Schema(
            description = "SHA-256 hash of the previously used API secret, if available.",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    String previousKeySecretHash;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false, length = 10)
    @Schema(
            description = "Environment associated with the API credential.",
            example = "TEST",
            allowableValues = {"TEST", "LIVE"}
    )
    Environment environment;

    @Column(nullable = false)
    @Builder.Default
    @Schema(
            description = "Indicates whether the API key is enabled or revoked.",
            example = "true"
    )
    boolean enabled = true;

    @Column(name = "last_used_at")
    @Schema(
            description = "Timestamp of the last successful authentication using this API key.",
            example = "2027-01-02T10:30:00Z"
    )
    Instant lastUsedAt;

    @Column(name = "rotated_at")
    @Schema(
            description = "Timestamp when this API key was replaced by a newer key. Null if never rotated.",
            example = "2027-01-02T10:30:00Z"
    )
    Instant rotatedAt;

    @Column(name = "grace_period_expires_at")
    @Schema(
            description = "Timestamp after which a rotated API key is no longer valid.",
            example = "2027-01-02T11:00:00Z"
    )
    Instant gracePeriodExpiresAt;

    @Schema(
            description = "Indicates whether the API key is currently within its rotation grace period.",
            example = "true"
    )
    public boolean isGracePeriodExpiresAt() {
        return gracePeriodExpiresAt != null
                && Instant.now().isBefore(getGracePeriodExpiresAt());
    }
}