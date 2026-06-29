package examen.ism.pattern.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record TransferRequest(
        @NotBlank
        String senderPhone,

        @NotBlank
        String receiverPhone,

        @NotNull
        @DecimalMin("0.01")
        BigDecimal amount
) {}
