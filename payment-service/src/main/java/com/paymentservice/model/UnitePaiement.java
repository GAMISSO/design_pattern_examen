package com.paymentservice.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entité représentant l'accumulation des paiements par service.
 * Agrège les paiements effectués pour chaque service (ISM, WOYAFAL, RAPIDO) par mois.
 */
@Entity
@Table(name = "unites_paiement", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"walletCode", "serviceProvider", "period"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UnitePaiement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String walletCode;

    @Column(nullable = false)
    private String phoneNumber;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private ServiceProvider serviceProvider;

    @Column(nullable = false)
    private String period;

    @Column(nullable = false)
    private Integer month;

    @Column(nullable = false)
    private Integer year;

    @Column(nullable = false)
    private BigDecimal totalAmount;

    @Column(nullable = false)
    private BigDecimal paidAmount;

    @Column(nullable = true)
    private BigDecimal remainingAmount;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private PaymentStatus paymentStatus;

    @Column(nullable = false)
    private Integer factureCount;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = true)
    private LocalDateTime lastPaymentAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.remainingAmount = this.totalAmount.subtract(this.paidAmount);
        if (this.paymentStatus == null) {
            this.paymentStatus = PaymentStatus.UNPAID;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.remainingAmount = this.totalAmount.subtract(this.paidAmount);
        if (this.paidAmount.compareTo(BigDecimal.ZERO) > 0) {
            if (this.paidAmount.compareTo(this.totalAmount) >= 0) {
                this.paymentStatus = PaymentStatus.PAID;
            } else {
                this.paymentStatus = PaymentStatus.PARTIALLY_PAID;
            }
        }
    }

    public enum ServiceProvider {
        ISM,
        WOYAFAL,
        RAPIDO,
        SENELEC,
        SEDES,
        OTHER
    }

    public enum PaymentStatus {
        UNPAID,
        PARTIALLY_PAID,
        PAID,
        OVERDUE,
        CANCELLED
    }
}
