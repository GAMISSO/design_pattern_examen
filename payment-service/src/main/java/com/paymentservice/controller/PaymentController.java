package com.paymentservice.controller;

import com.paymentservice.repository.FactureIsmRepository;
import com.paymentservice.repository.FactureWoyafalRepository;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/factures")
public class PaymentController {

    private final FactureIsmRepository factureIsmRepository;
    private final FactureWoyafalRepository factureWoyafalRepository;

    public PaymentController(FactureIsmRepository factureIsmRepository,
            FactureWoyafalRepository factureWoyafalRepository) {
        this.factureIsmRepository = factureIsmRepository;
        this.factureWoyafalRepository = factureWoyafalRepository;
    }

    @GetMapping("/current")
    public ResponseEntity<List<Map<String, Object>>> getCurrentInvoices(
            @RequestParam String walletCode,
            @RequestParam(required = false) String unite) {
        LocalDate today = LocalDate.now();
        List<Map<String, Object>> invoices = new ArrayList<>();

        if (unite == null || "ISM".equalsIgnoreCase(unite)) {
            factureIsmRepository.findByWalletCode(walletCode).stream()
                    .filter(facture -> isCurrentMonth(facture.getCreatedAt(), today))
                    .map(facture -> toInvoiceMap(
                    "ISM",
                    facture.getReference(),
                    facture.getWalletCode(),
                    facture.getAmount(),
                    facture.getStatus().name(),
                    facture.getDescription(),
                    facture.getCreatedAt()))
                    .forEach(invoices::add);
        }

        if (unite == null || "WOYAFAL".equalsIgnoreCase(unite)) {
            factureWoyafalRepository.findByWalletCode(walletCode).stream()
                    .filter(facture -> isCurrentMonth(facture.getCreatedAt(), today))
                    .map(facture -> toInvoiceMap(
                    "WOYAFAL",
                    facture.getReference(),
                    facture.getWalletCode(),
                    facture.getAmount(),
                    facture.getStatus().name(),
                    facture.getDescription(),
                    facture.getCreatedAt()))
                    .forEach(invoices::add);
        }

        return ResponseEntity.ok(invoices);
    }

    @GetMapping("/periode")
    public ResponseEntity<List<Map<String, Object>>> getInvoicesForPeriod(
            @RequestParam String walletCode,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        LocalDateTime start = debut.atStartOfDay();
        LocalDateTime end = fin.plusDays(1).atStartOfDay().minusNanos(1);
        List<Map<String, Object>> invoices = new ArrayList<>();

        factureIsmRepository.findByWalletCode(walletCode).stream()
                .filter(facture -> isBetween(facture.getCreatedAt(), start, end))
                .map(facture -> toInvoiceMap(
                "ISM",
                facture.getReference(),
                facture.getWalletCode(),
                facture.getAmount(),
                facture.getStatus().name(),
                facture.getDescription(),
                facture.getCreatedAt()))
                .forEach(invoices::add);

        factureWoyafalRepository.findByWalletCode(walletCode).stream()
                .filter(facture -> isBetween(facture.getCreatedAt(), start, end))
                .map(facture -> toInvoiceMap(
                "WOYAFAL",
                facture.getReference(),
                facture.getWalletCode(),
                facture.getAmount(),
                facture.getStatus().name(),
                facture.getDescription(),
                facture.getCreatedAt()))
                .forEach(invoices::add);

        return ResponseEntity.ok(invoices);
    }

    private boolean isCurrentMonth(LocalDateTime createdAt, LocalDate today) {
        return createdAt.getYear() == today.getYear() && createdAt.getMonth() == today.getMonth();
    }

    private boolean isBetween(LocalDateTime createdAt, LocalDateTime start, LocalDateTime end) {
        return !createdAt.isBefore(start) && !createdAt.isAfter(end);
    }

    private Map<String, Object> toInvoiceMap(
            String source,
            String reference,
            String walletCode,
            BigDecimal amount,
            String status,
            String description,
            LocalDateTime createdAt) {
        Map<String, Object> invoice = new LinkedHashMap<>();
        invoice.put("source", source);
        invoice.put("reference", reference);
        invoice.put("walletCode", walletCode);
        invoice.put("amount", amount);
        invoice.put("status", status);
        invoice.put("description", description);
        invoice.put("createdAt", createdAt);
        return invoice;
    }
}
