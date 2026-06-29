package examen.ism.pattern.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import examen.ism.pattern.dto.*;
import examen.ism.pattern.mapper.WalletMapper;
import examen.ism.pattern.model.User;
import examen.ism.pattern.model.Wallet;
import examen.ism.pattern.model.WalletEvent;
import examen.ism.pattern.repository.IUserRepository;
import examen.ism.pattern.repository.IWalletEventRepository;
import examen.ism.pattern.repository.IWalletRepository;
import examen.ism.pattern.service.IWalletService;
import examen.ism.pattern.seed.WalletSeeder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class WalletServiceImpl implements IWalletService {

    private final IWalletRepository walletRepository;
    private final IUserRepository userRepository;
    private final IWalletEventRepository walletEventRepository;
    private final WalletSeeder walletSeeder;

    @Override
    @Transactional
    public WalletResponse createWallet(CreateWalletRequest request) {
        // Créer ou récupérer l'utilisateur
        User user = userRepository.findByPhoneNumber(request.phoneNumber())
                .orElseGet(() -> {
                    User newUser = new User();
                    newUser.setEmail(request.email());
                    newUser.setPhoneNumber(request.phoneNumber());
                    return userRepository.save(newUser);
                });

        // Créer le portefeuille
        Wallet wallet = new Wallet();
        wallet.setOwner(user);
        wallet.setCode(request.code());
        wallet.setCurrency(request.currency());
        wallet.setBalance(request.initialBalance());

        Wallet savedWallet = walletRepository.save(wallet);

        WalletEvent initialEvent = new WalletEvent();
        initialEvent.setWalletId(savedWallet.getId());
        initialEvent.setEventType("WALLET_CREATED");
        initialEvent.setAmount(request.initialBalance());
        initialEvent.setFees(BigDecimal.ZERO);
        initialEvent.setMetadata("Wallet created with currency " + request.currency());
        initialEvent.setStatus("SUCCESS");
        initialEvent.setCreatedAt(LocalDateTime.now());
        walletEventRepository.save(initialEvent);

        log.info("Wallet created: {} with balance: {}", savedWallet.getCode(), savedWallet.getBalance());

        return WalletMapper.toResponse(savedWallet);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<WalletResponse> getAllWallets(Pageable pageable) {
        return walletRepository.findAll(pageable)
                .map(WalletMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public WalletResponse getWalletByPhoneNumber(String phoneNumber) {
        Wallet wallet = walletRepository.findByOwner_PhoneNumber(phoneNumber)
                .orElseThrow(() -> new RuntimeException("Wallet not found for phone: " + phoneNumber));
        return WalletMapper.toResponse(wallet);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getBalance(String phoneNumber) {
        Wallet wallet = walletRepository.findByOwner_PhoneNumber(phoneNumber)
                .orElseThrow(() -> new RuntimeException("Wallet not found for phone: " + phoneNumber));

        // Recalculer le solde à partir des événements
        return calculateBalanceFromEvents(wallet.getId());
    }

    @Override
    @Transactional
    public WalletResponse deposit(Long walletId, DepositRequest request) {
        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        wallet.setBalance(wallet.getBalance().add(request.amount()));
        Wallet updated = walletRepository.save(wallet);

        WalletEvent depositEvent = new WalletEvent();
        depositEvent.setWalletId(updated.getId());
        depositEvent.setEventType("DEPOSIT");
        depositEvent.setAmount(request.amount());
        depositEvent.setFees(BigDecimal.ZERO);
        depositEvent.setMetadata("Deposit via " + request.paymentMethod());
        depositEvent.setStatus("SUCCESS");
        depositEvent.setCreatedAt(LocalDateTime.now());
        walletEventRepository.save(depositEvent);

        log.info("Deposit of {} made on wallet {}", request.amount(), walletId);

        return WalletMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public WalletResponse withdraw(WithdrawRequest request) {
        Wallet wallet = walletRepository.findByOwner_PhoneNumber(request.phoneNumber())
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        // Calcul des frais: 1% plafonné à 5000 CFA
        BigDecimal fees = request.amount()
                .multiply(new BigDecimal("0.01"))
                .min(new BigDecimal("5000"));

        BigDecimal totalAmount = request.amount().add(fees);

        if (wallet.getBalance().compareTo(totalAmount) < 0) {
            throw new RuntimeException("Insufficient balance");
        }

        wallet.setBalance(wallet.getBalance().subtract(totalAmount));
        Wallet updated = walletRepository.save(wallet);

        WalletEvent withdrawEvent = new WalletEvent();
        withdrawEvent.setWalletId(updated.getId());
        withdrawEvent.setEventType("WITHDRAW");
        withdrawEvent.setAmount(request.amount());
        withdrawEvent.setFees(fees);
        withdrawEvent.setMetadata("Withdrawal of " + request.amount() + " with fees " + fees);
        withdrawEvent.setStatus("SUCCESS");
        withdrawEvent.setCreatedAt(LocalDateTime.now());
        walletEventRepository.save(withdrawEvent);

        log.info("Withdrawal of {} (fees: {}) from wallet {}", request.amount(), fees, wallet.getOwner().getPhoneNumber());

        return WalletMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public WalletResponse transfer(TransferRequest request) {
        Wallet sender = walletRepository.findByOwner_PhoneNumber(request.senderPhone())
                .orElseThrow(() -> new RuntimeException("Sender wallet not found"));

        Wallet receiver = walletRepository.findByOwner_PhoneNumber(request.receiverPhone())
                .orElseThrow(() -> new RuntimeException("Receiver wallet not found"));

        if (sender.getBalance().compareTo(request.amount()) < 0) {
            throw new RuntimeException("Insufficient balance");
        }

        sender.setBalance(sender.getBalance().subtract(request.amount()));
        receiver.setBalance(receiver.getBalance().add(request.amount()));

        walletRepository.save(sender);
        Wallet updatedReceiver = walletRepository.save(receiver);

        WalletEvent sentEvent = new WalletEvent();
        sentEvent.setWalletId(sender.getId());
        sentEvent.setEventType("TRANSFER_SENT");
        sentEvent.setAmount(request.amount());
        sentEvent.setFees(BigDecimal.ZERO);
        sentEvent.setMetadata("Transfer to " + request.receiverPhone());
        sentEvent.setStatus("SUCCESS");
        sentEvent.setCreatedAt(LocalDateTime.now());
        walletEventRepository.save(sentEvent);

        WalletEvent receivedEvent = new WalletEvent();
        receivedEvent.setWalletId(updatedReceiver.getId());
        receivedEvent.setEventType("TRANSFER_RECEIVED");
        receivedEvent.setAmount(request.amount());
        receivedEvent.setFees(BigDecimal.ZERO);
        receivedEvent.setMetadata("Transfer from " + request.senderPhone());
        receivedEvent.setStatus("SUCCESS");
        receivedEvent.setCreatedAt(LocalDateTime.now());
        walletEventRepository.save(receivedEvent);

        log.info("Transfer of {} from {} to {}", request.amount(), request.senderPhone(), request.receiverPhone());

        return WalletMapper.toResponse(updatedReceiver);
    }

    @Override
    @Transactional
    public WalletResponse payInvoice(PaymentRequest request) {
        Wallet wallet = walletRepository.findByOwner_PhoneNumber(request.phoneNumber())
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        if (wallet.getBalance().compareTo(request.amount()) < 0) {
            throw new RuntimeException("Insufficient balance");
        }

        wallet.setBalance(wallet.getBalance().subtract(request.amount()));
        Wallet updated = walletRepository.save(wallet);

        WalletEvent paymentEvent = new WalletEvent();
        paymentEvent.setWalletId(updated.getId());
        paymentEvent.setEventType("PAYMENT");
        paymentEvent.setAmount(request.amount());
        paymentEvent.setFees(BigDecimal.ZERO);
        paymentEvent.setMetadata("Payment for service " + request.serviceName());
        paymentEvent.setStatus("SUCCESS");
        paymentEvent.setCreatedAt(LocalDateTime.now());
        walletEventRepository.save(paymentEvent);

        log.info("Payment of {} for {} service on wallet {}", request.amount(), request.serviceName(), wallet.getOwner().getPhoneNumber());

        return WalletMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public WalletResponse payInvoices(String phoneNumber, String serviceName, List<String> factureReferences) {
        Wallet wallet = walletRepository.findByOwner_PhoneNumber(phoneNumber)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        // TODO: Implémenter le paiement des factures spécifiques
        log.info("Paying {} invoices for {} service on wallet {}", factureReferences.size(), serviceName, phoneNumber);

        return WalletMapper.toResponse(wallet);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getTransactionHistory(String phoneNumber) {
        Wallet wallet = walletRepository.findByOwner_PhoneNumber(phoneNumber)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        return walletEventRepository.findByWalletIdOrderByCreatedAtDesc(wallet.getId())
                .stream()
                .map(WalletMapper::toTransactionResponse)
                .toList();
    }

    @Override
    public void seedDatabase(int numWallets, int eventsPerWallet) {
        walletSeeder.seed(numWallets, eventsPerWallet);
    }

    @Override
    public BigDecimal calculateBalanceFromEvents(Long walletId) {
        BigDecimal balance = BigDecimal.ZERO;
        List<WalletEvent> events = walletEventRepository.findByWalletIdOrderByCreatedAtAsc(walletId);

        // Recalcule le solde à partir de tous les événements
        // Event Sourcing Pattern: Replay tous les événements pour calculer le solde courant
        for (WalletEvent event : events) {
            switch (event.getEventType()) {
                case "WALLET_CREATED", "DEPOSIT", "TRANSFER_RECEIVED" ->
                    balance = balance.add(event.getAmount());
                case "WITHDRAW", "TRANSFER_SENT", "PAYMENT" ->
                    balance = balance.subtract(event.getAmount());
                case "PAYMENT_REFUND" ->
                    balance = balance.add(event.getAmount());
            }
        }

        return balance.max(BigDecimal.ZERO);
    }
}
