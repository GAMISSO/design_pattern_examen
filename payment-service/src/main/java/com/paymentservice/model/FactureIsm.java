package com.paymentservice.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entité représentant une facture ISM (Institut Supérieur de Management).
 * Contient les informations sur les frais de scolarité et autres services d'éducation.
 */
@Entity
@Table(name = "factures_ism")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FactureIsm {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String reference;

    @Column(nullable = false)
    private String walletCode;

    @Column(nullable = false)
    private String studentId;

    @Column(nullable = false, length = 100)
    private String description;

    @Column(nullable = false)
    private BigDecimal amount;

    @Column(nullable = false)
    private String month;

    @Column(nullable = false)
    private String year;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private FactureStatus status;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = true)
    private LocalDateTime paidAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.status == null) {
            this.status = FactureStatus.UNPAID;
        }
    }

    public enum FactureStatus {
        UNPAID,
        PAID,
        PARTIALLY_PAID,
        OVERDUE,
        CANCELLED
    }
}
