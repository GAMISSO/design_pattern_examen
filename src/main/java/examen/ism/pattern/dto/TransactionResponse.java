package examen.ism.pattern.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponse(
        Long id,
        String type,
        BigDecimal amount,
        String status,
        String description,
        LocalDateTime createdAt
        ) {

}
