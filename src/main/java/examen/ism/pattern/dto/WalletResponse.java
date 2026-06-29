package examen.ism.pattern.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record WalletResponse(
        Long id,
        String code,
        String phoneNumber,
        String currency,
        BigDecimal balance,
        LocalDateTime createdAt
) {}
