
package com.razorpay.merchant_service.dto.request;

import com.razorpay.common_lib.enums.Environment;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(
        name = "CreateApiKeyRequest",
        description = "Request payload for generating a merchant API key."
)
public record CreateApiKeyRequest(

        @NotNull(message = "Environment is required.")
        @Schema(
                description = "Environment in which the API key will be used.",
                example = "TEST",
                requiredMode = Schema.RequiredMode.REQUIRED,
                implementation = Environment.class
        )
        Environment environment

) {
}
