package com.razorpay.vault_service.dto.request;

import com.razorpay.vault_service.validation.ExpiryYear;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.LuhnCheck;

import java.util.UUID;

@Schema(
        name = "TokenizeRequest",
        description = "Request containing card details required to tokenize a payment card"
)
public record TokenizeRequest(

        @NotBlank(message = "PAN is required")
        @LuhnCheck(message = "Invalid card number")
        @Pattern(regexp = "^[0-9]{13,19}$", message = "PAN length is invalid")
        @Schema(
                description = "Primary Account Number (PAN) of the card. Must contain 13 to 19 digits and pass Luhn validation.",
                example = "4111111111111111",
                minLength = 13,
                maxLength = 19,
                requiredMode = Schema.RequiredMode.REQUIRED,
                accessMode = Schema.AccessMode.WRITE_ONLY
        )
        String pan,

        @NotBlank(message = "CVV is required")
        @Pattern(regexp = "^[0-9]{3,4}$", message = "CVV length is invalid")
        @Schema(
                description = "Card Verification Value (CVV). Must contain 3 or 4 digits.",
                example = "123",
                minLength = 3,
                maxLength = 4,
                requiredMode = Schema.RequiredMode.REQUIRED,
                accessMode = Schema.AccessMode.WRITE_ONLY
        )
        String cvv,

        @NotNull(message = "Expiry month is required")
        @Min(value = 1, message = "Expiry must be between 1 to 12")
        @Max(value = 12, message = "Expiry must be between 1 to 12")
        @Schema(
                description = "Card expiry month, from 1 to 12",
                example = "12",
                minimum = "1",
                maximum = "12",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        Integer expiryMonth,

        @NotNull(message = "Expiry year is required")
        @ExpiryYear
        @Schema(
                description = "Card expiry year. Must satisfy the custom expiry-year validation.",
                example = "2029",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        Integer expiryYear,

        @Schema(
                description = "Unique identifier of the customer associated with the card",
                example = "550e8400-e29b-41d4-a716-446655440000"
        )
        UUID customerId,

        @Size(min = 3, message = "Card Holder name should have at least 3 characters")
        @Schema(
                description = "Name of the cardholder",
                example = "JOHN DOE",
                minLength = 3
        )
        String cardHolderName
) {
}