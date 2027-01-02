package com.razorpay.merchant_service.entity;

import com.razorpay.common_lib.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "customer",
        indexes = {
                @Index(name = "idx_customer_merchant_id", columnList = "merchant_id"),
                @Index(name = "idx_customer_email", columnList = "email")
        }
)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString(exclude = "merchant")
@FieldDefaults(level = AccessLevel.PRIVATE)
@Schema(
        name = "Customer",
        description = "Customer entity representing an end customer or payer associated with a specific merchant."
)
public class Customer extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Schema(
            description = "Unique identifier of the customer.",
            example = "550e8400-e29b-41d4-a716-446655440000"
    )
    UUID id;

    @NotNull
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "merchant_id", nullable = false, updatable = false)
    @Schema(
            description = "Merchant associated with the customer. Immutable after creation.",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    Merchant merchant;

    @Size(max = 200)
    @Column(length = 200)
    @Schema(
            description = "Full name of the customer.",
            example = "Rahul Sharma",
            maxLength = 200
    )
    String name;

    @Email
    @Size(max = 254)
    @Column(length = 254)
    @Schema(
            description = "Customer email address. Optional when a contact number is provided. Stored in lowercase.",
            example = "rahul@example.com",
            maxLength = 254
    )
    String email;

    @Pattern(regexp = "^\\+?[0-9]{7,15}$")
    @Column(name = "contact_number", length = 16)
    @Schema(
            description = "Customer phone number containing 7 to 15 digits, with an optional leading plus sign.",
            example = "+919876543210",
            pattern = "^\\+?[0-9]{7,15}$",
            maxLength = 16
    )
    String phone;

    @Column(name = "deleted_at")
    @Schema(
            description = "Timestamp indicating when the customer was soft-deleted. Null indicates an active customer.",
            example = "2027-01-02T10:30:00Z",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    Instant deletedAt;

    @PrePersist
    @PreUpdate
    void normalize() {
        if (name != null) name = name.trim();

        if (email != null) {
            email = email.trim().toLowerCase();
            if (email.isEmpty()) email = null;
        }

        if (phone != null) {
            phone = phone.trim();
            if (phone.isEmpty()) phone = null;
        }
    }
}