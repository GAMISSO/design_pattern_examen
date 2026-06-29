package examen.ism.pattern.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record CreateWalletRequest(
        @NotBlank(message = "Phone number is required")
        @Size(min = 10, max = 20)
        String phoneNumber,

        @NotBlank(message = "Email is required")
        @Email
        String email,

        @NotNull(message = "Initial balance is required")
        @DecimalMin(value = "0.0", inclusive = false)
        BigDecimal initialBalance,

        @NotBlank(message = "Wallet code is required")
        String code,

        @NotBlank(message = "Currency is required")
        String currency
) {}
