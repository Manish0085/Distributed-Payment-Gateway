package com.razorpay.merchant_service.entity;

import com.razorpay.common_lib.entity.BaseEntity;
import com.razorpay.common_lib.enums.BusinessType;
import com.razorpay.common_lib.enums.MerchantStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.UUID;

@Entity
@Table(
        name = "merchant",
        indexes = {
                @Index(name = "idx_merchant_status", columnList = "merchant_status")
        }
)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@Schema(
        name = "Merchant",
        description = "Merchant entity representing a business registered on the payment gateway to accept and process payments."
)
public class Merchant extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Schema(
            description = "Unique internal identifier of the merchant.",
            example = "550e8400-e29b-41d4-a716-446655440000"
    )
    UUID id;

    @NotBlank
    @Size(max = 200)
    @Column(nullable = false, length = 200)
    @Schema(
            description = "Legal name or owner's name registered with the merchant account.",
            example = "Rahul Sharma",
            maxLength = 200,
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    String name;

    @NotBlank
    @Email
    @Size(max = 254)
    @Column(nullable = false, unique = true, length = 254)
    @Schema(
            description = "Unique merchant email address used for login and communication. Stored in lowercase.",
            example = "merchant@example.com",
            maxLength = 254,
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    String email;

    @Pattern(regexp = "^\\+?[0-9]{7,15}$")
    @Column(name = "contact_number", length = 16)
    @Schema(
            description = "Merchant contact number containing 7 to 15 digits with an optional leading plus sign.",
            example = "+919876543210",
            pattern = "^\\+?[0-9]{7,15}$",
            maxLength = 16
    )
    String contactNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "business_type", length = 30)
    @Schema(
            description = "Legal structure or classification of the registered business.",
            example = "PRIVATE_LIMITED"
    )
    BusinessType businessType;

    @Size(max = 200)
    @Column(name = "business_name", length = 70)
    @Schema(
            description = "Registered or trading name of the business.",
            example = "ABC Technologies",
            maxLength = 200
    )
    String businessName;

    @Size(max = 2048)
    @Column(name = "website_url", length = 200)
    @Schema(
            description = "Merchant website URL used during the KYC verification process.",
            example = "https://www.example.com",
            maxLength = 2048
    )
    String websiteUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "merchant_status", nullable = false, length = 30)
    @Builder.Default
    @Schema(
            description = "Current lifecycle status of the merchant account. New merchants start with PENDING_KYC.",
            example = "PENDING_KYC",
            defaultValue = "PENDING_KYC",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    MerchantStatus merchantStatus = MerchantStatus.PENDING_KYC;

    @Pattern(regexp = "^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][1-9A-Z]Z[0-9A-Z]$")
    @Column(name = "gst_id", length = 20)
    @Schema(
            description = "15-character GST Identification Number of the merchant. Optional and unique when present.",
            example = "22AAAAA0000A1Z5",
            pattern = "^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][1-9A-Z]Z[0-9A-Z]$",
            maxLength = 20
    )
    String gstId;

    @Pattern(regexp = "^[A-Z]{5}[0-9]{4}[A-Z]$")
    @Column(name = "pan_id", length = 10)
    @Schema(
            description = "10-character Permanent Account Number (PAN) used for merchant KYC verification.",
            example = "ABCDE1234F",
            pattern = "^[A-Z]{5}[0-9]{4}[A-Z]$",
            maxLength = 10
    )
    String panId;

    @Pattern(regexp = "^[0-9]{9,18}$")
    @Column(name = "settlement_bank_account", length = 18)
    @Schema(
            description = "Bank account number where merchant settlements are deposited. Contains 9 to 18 digits.",
            example = "123456789012",
            pattern = "^[0-9]{9,18}$",
            maxLength = 18
    )
    String settlementBankAccount;

    @Pattern(regexp = "^[A-Z]{4}0[A-Z0-9]{6}$")
    @Column(name = "settlement_bank_ifsc", length = 11)
    @Schema(
            description = "11-character IFSC code identifying the merchant's settlement bank branch.",
            example = "HDFC0001234",
            pattern = "^[A-Z]{4}0[A-Z0-9]{6}$",
            maxLength = 11
    )
    String settlementBankIfsc;

    @Size(max = 200)
    @Column(name = "settlement_account_holder_name", length = 200)
    @Schema(
            description = "Name of the settlement bank account holder used for bank account name verification.",
            example = "Rahul Sharma",
            maxLength = 200
    )
    String settlementAccountHolderName;
}