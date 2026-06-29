package examen.ism.pattern.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/external/factures")
@RequiredArgsConstructor
public class ExternalProxyController {

    @GetMapping("/{walletCode}/current")
    public ResponseEntity<ApiResponse<?>> getCurrentInvoices(
            @PathVariable String walletCode,
            @RequestParam(required = false) String unite) {
        // TODO: Call payment-service to get invoices
        // For now, return placeholder
        return ResponseEntity.ok(ApiResponse.success(
                Map.of("message", "Invoices for " + walletCode, "unite", unite != null ? unite : "ALL")
        ));
    }

    @GetMapping("/{walletCode}/periode")
    public ResponseEntity<ApiResponse<?>> getInvoicesForPeriod(
            @PathVariable String walletCode,
            @RequestParam String debut,
            @RequestParam String fin) {
        // TODO: Call payment-service with date range
        return ResponseEntity.ok(ApiResponse.success(
                Map.of("message", "Invoices from " + debut + " to " + fin)
        ));
    }

    @PostMapping("/{walletCode}/notify")
    public ResponseEntity<ApiResponse<?>> notifyUnpaidInvoices(
            @PathVariable String walletCode) {
        // TODO: Webhook receiver from payment-service
        return ResponseEntity.ok(ApiResponse.success("Notification processed"));
    }
}
