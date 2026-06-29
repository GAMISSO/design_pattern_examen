package com.paymentservice.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entité représentant une facture WOYAFAL (Électricité/Eau).
 * Contient les informations sur les services publics (électricité, eau).
 */
@Entity
@Table(name = "factures_woyafal")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FactureWoyafal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String reference;

    @Column(nullable = false)
    private String walletCode;

    @Column(nullable = false)
    private String customerId;

    @Column(nullable = false, length = 50)
    private String meterNumber;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private ServiceType serviceType;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private BigDecimal amount;

    @Column(nullable = false)
    private String period;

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

    public enum ServiceType {
        ELECTRICITY,
        WATER,
        GAS,
        BOTH_ELECTRICITY_WATER,
        COMBINED_SERVICES
    }

    public enum FactureStatus {
        UNPAID,
        PAID,
        PARTIALLY_PAID,
        OVERDUE,
        CANCELLED
    }
}
