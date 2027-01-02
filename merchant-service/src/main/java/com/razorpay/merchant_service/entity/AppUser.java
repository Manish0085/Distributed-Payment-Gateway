package com.razorpay.merchant_service.entity;

import com.razorpay.common_lib.entity.BaseEntity;
import com.razorpay.common_lib.enums.UserRole;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.UUID;

@Entity
@Table(
        name = "app_user",
        indexes = {
                @Index(name = "idx_app_user_merchant_id", columnList = "merchant_id")
        }
)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString(exclude = {"passwordHash", "merchant"})
@FieldDefaults(level = AccessLevel.PRIVATE)
@Schema(
        name = "AppUser",
        description = "Dashboard user entity representing a merchant-associated user or a platform-level administrator."
)
public class AppUser extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Schema(
            description = "Unique identifier of the application user.",
            example = "550e8400-e29b-41d4-a716-446655440000"
    )
    UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "merchant_id")
    @Schema(
            description = "Merchant associated with the user. Null for platform-level users.",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    Merchant merchant;

    @NotBlank
    @Email
    @Size(max = 254)
    @Column(nullable = false, unique = true, length = 254)
    @Schema(
            description = "Unique login email address of the user. Stored in lowercase.",
            example = "merchant@example.com",
            maxLength = 254,
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    String email;

    @NotBlank
    @Size(max = 100)
    @Column(name = "password_hash", nullable = false, length = 100)
    @Schema(
            description = "BCrypt or Argon2 password hash. Raw passwords must never be exposed through API responses.",
            example = "$2a$10$exampleHashedPassword",
            accessMode = Schema.AccessMode.WRITE_ONLY,
            maxLength = 100
    )
    String passwordHash;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Schema(
            description = "Role assigned to the application user, determining dashboard permissions.",
            example = "ADMIN",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    UserRole role;

    @PrePersist
    @PreUpdate
    void normalize() {
        if (email != null) email = email.trim().toLowerCase();
    }
}