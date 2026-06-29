package examen.ism.pattern.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.net.URI;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/external/factures")
@RequiredArgsConstructor
public class ExternalProxyController {

    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${payment.service.base-url:http://localhost:8081}")
    private String paymentServiceBaseUrl;

    @GetMapping("/{walletCode}/current")
    public ResponseEntity<ApiResponse<List<?>>> getCurrentInvoices(
            @PathVariable String walletCode,
            @RequestParam(required = false) String unite) {
        StringBuilder urlBuilder = new StringBuilder(paymentServiceBaseUrl)
                .append("/api/factures/current?walletCode=")
                .append(walletCode);

        if (unite != null && !unite.isBlank()) {
            urlBuilder.append("&unite=").append(unite);
        }

        return forwardListRequest(urlBuilder.toString());
    }

    @GetMapping("/{walletCode}/periode")
    public ResponseEntity<ApiResponse<List<?>>> getInvoicesForPeriod(
            @PathVariable String walletCode,
            @RequestParam String debut,
            @RequestParam String fin) {
        String url = paymentServiceBaseUrl
                + "/api/factures/periode?walletCode=" + walletCode
                + "&debut=" + debut
                + "&fin=" + fin;

        return forwardListRequest(url);
    }

    @PostMapping("/{walletCode}/notify")
    public ResponseEntity<ApiResponse<Map<String, Object>>> notifyUnpaidInvoices(
            @PathVariable String walletCode) {
        return ResponseEntity.ok(ApiResponse.success(Map.of(
                "walletCode", walletCode,
                "message", "Notification processed"
        )));
    }

    private ResponseEntity<ApiResponse<List<?>>> forwardListRequest(String url) {
        try {
            List<?> invoices = restTemplate.getForObject(URI.create(url), List.class);
            return ResponseEntity.ok(ApiResponse.success(invoices == null ? List.of() : invoices));
        } catch (RestClientException exception) {
            return ResponseEntity.status(502)
                    .body(ApiResponse.error("payment-service unavailable: " + exception.getMessage()));
        }
    }
}
