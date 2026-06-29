package examen.ism.pattern.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import examen.ism.pattern.dto.*;
import examen.ism.pattern.service.IWalletService;
import examen.ism.pattern.controller.ApiResponse;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/wallets")
@RequiredArgsConstructor
public class WalletController {

    private final IWalletService walletService;

    @PostMapping("/seed")
    public ResponseEntity<String> seedDatabase(
            @RequestParam(defaultValue = "10") int numWallets,
            @RequestParam(defaultValue = "100") int eventsPerWallet) {
        walletService.seedDatabase(numWallets, eventsPerWallet);
        return ResponseEntity.ok("Database seeded with " + numWallets + " wallets");
    }

    @PostMapping
    public ResponseEntity<ApiResponse<WalletResponse>> createWallet(
            @RequestBody @Valid CreateWalletRequest request) {
        WalletResponse response = walletService.createWallet(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<WalletResponse>>> getAllWallets(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<WalletResponse> response = walletService.getAllWallets(pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/{phoneNumber}")
    public ResponseEntity<ApiResponse<WalletResponse>> getWalletByPhone(
            @PathVariable String phoneNumber) {
        WalletResponse response = walletService.getWalletByPhoneNumber(phoneNumber);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/{phoneNumber}/balance")
    public ResponseEntity<ApiResponse<Map<String, BigDecimal>>> getBalance(
            @PathVariable String phoneNumber) {
        BigDecimal balance = walletService.getBalance(phoneNumber);
        return ResponseEntity.ok(ApiResponse.success(Map.of("balance", balance)));
    }

    @PostMapping("/{walletId}/deposit")
    public ResponseEntity<ApiResponse<WalletResponse>> deposit(
            @PathVariable Long walletId,
            @RequestBody @Valid DepositRequest request) {
        WalletResponse response = walletService.deposit(walletId, request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/withdraw")
    public ResponseEntity<ApiResponse<WalletResponse>> withdraw(
            @RequestBody @Valid WithdrawRequest request) {
        WalletResponse response = walletService.withdraw(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/transfer")
    public ResponseEntity<ApiResponse<WalletResponse>> transfer(
            @RequestBody @Valid TransferRequest request) {
        WalletResponse response = walletService.transfer(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/pay")
    public ResponseEntity<ApiResponse<WalletResponse>> payInvoice(
            @RequestBody @Valid PaymentRequest request) {
        WalletResponse response = walletService.payInvoice(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/pay-factures")
    public ResponseEntity<ApiResponse<WalletResponse>> payInvoices(
            @RequestParam String phoneNumber,
            @RequestParam String serviceName,
            @RequestBody List<String> factureReferences) {
        WalletResponse response = walletService.payInvoices(phoneNumber, serviceName, factureReferences);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/{phoneNumber}/transactions")
    public ResponseEntity<ApiResponse<List<TransactionResponse>>> getTransactionHistory(
            @PathVariable String phoneNumber) {
        List<TransactionResponse> response = walletService.getTransactionHistory(phoneNumber);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
