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
        User user = userRepository.findByPhoneNumber(request.getPhoneNumber())
                .orElseGet(() -> {
                    User newUser = User.builder()
                            .email(request.getEmail())
                            .phoneNumber(request.getPhoneNumber())
                            .build();
                    return userRepository.save(newUser);
                });

        // Créer le portefeuille
        Wallet wallet = Wallet.builder()
                .user(user)
                .code(request.getCode())
                .phoneNumber(request.getPhoneNumber())
                .currency(request.getCurrency())
                .balance(request.getInitialBalance() != null ? request.getInitialBalance() : BigDecimal.ZERO)
                .build();

        Wallet savedWallet = walletRepository.save(wallet);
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
        Wallet wallet = walletRepository.findByPhoneNumber(phoneNumber)
                .orElseThrow(() -> new RuntimeException("Wallet not found for phone: " + phoneNumber));
        return WalletMapper.toResponse(wallet);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getBalance(String phoneNumber) {
        Wallet wallet = walletRepository.findByPhoneNumber(phoneNumber)
                .orElseThrow(() -> new RuntimeException("Wallet not found for phone: " + phoneNumber));
        
        // Recalculer le solde à partir des événements
        return calculateBalanceFromEvents(wallet.getId());
    }

    @Override
    @Transactional
    public WalletResponse deposit(Long walletId, DepositRequest request) {
        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        wallet.setBalance(wallet.getBalance().add(request.getAmount()));
        Wallet updated = walletRepository.save(wallet);
        log.info("Deposit of {} made on wallet {}", request.getAmount(), walletId);

        return WalletMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public WalletResponse withdraw(WithdrawRequest request) {
        Wallet wallet = walletRepository.findByPhoneNumber(request.getPhoneNumber())
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        // Calcul des frais: 1% plafonné à 5000 CFA
        BigDecimal fees = request.getAmount()
                .multiply(new BigDecimal("0.01"))
                .min(new BigDecimal("5000"));

        BigDecimal totalAmount = request.getAmount().add(fees);

        if (wallet.getBalance().compareTo(totalAmount) < 0) {
            throw new RuntimeException("Insufficient balance");
        }

        wallet.setBalance(wallet.getBalance().subtract(totalAmount));
        Wallet updated = walletRepository.save(wallet);
        log.info("Withdrawal of {} (fees: {}) from wallet {}", request.getAmount(), fees, wallet.getPhoneNumber());

        return WalletMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public WalletResponse transfer(TransferRequest request) {
        Wallet sender = walletRepository.findByPhoneNumber(request.getSenderPhone())
                .orElseThrow(() -> new RuntimeException("Sender wallet not found"));
        
        Wallet receiver = walletRepository.findByPhoneNumber(request.getReceiverPhone())
                .orElseThrow(() -> new RuntimeException("Receiver wallet not found"));

        if (sender.getBalance().compareTo(request.getAmount()) < 0) {
            throw new RuntimeException("Insufficient balance");
        }

        sender.setBalance(sender.getBalance().subtract(request.getAmount()));
        receiver.setBalance(receiver.getBalance().add(request.getAmount()));

        walletRepository.save(sender);
        Wallet updatedReceiver = walletRepository.save(receiver);
        log.info("Transfer of {} from {} to {}", request.getAmount(), request.getSenderPhone(), request.getReceiverPhone());

        return WalletMapper.toResponse(updatedReceiver);
    }

    @Override
    @Transactional
    public WalletResponse payInvoice(PaymentRequest request) {
        Wallet wallet = walletRepository.findByPhoneNumber(request.getPhoneNumber())
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        if (wallet.getBalance().compareTo(request.getAmount()) < 0) {
            throw new RuntimeException("Insufficient balance");
        }

        wallet.setBalance(wallet.getBalance().subtract(request.getAmount()));
        Wallet updated = walletRepository.save(wallet);
        log.info("Payment of {} for {} service on wallet {}", request.getAmount(), request.getServiceName(), wallet.getPhoneNumber());

        return WalletMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public WalletResponse payInvoices(String phoneNumber, String serviceName, List<String> factureReferences) {
        Wallet wallet = walletRepository.findByPhoneNumber(phoneNumber)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));
        
        // TODO: Implémenter le paiement des factures spécifiques
        log.info("Paying {} invoices for {} service on wallet {}", factureReferences.size(), serviceName, phoneNumber);

        return WalletMapper.toResponse(wallet);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getTransactionHistory(String phoneNumber) {
        Wallet wallet = walletRepository.findByPhoneNumber(phoneNumber)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        return walletEventRepository.findByWalletIdOrderByCreatedAtDesc(wallet.getId())
                .stream()
                .map(event -> new TransactionResponse(
                        event.getId(),
                        event.getType().toString(),
                        event.getAmount(),
                        event.getStatus(),
                        event.getDescription(),
                        event.getCreatedAt()
                ))
                .toList();
    }

    @Override
    public void seedDatabase(int numWallets, int eventsPerWallet) {
        walletSeeder.seed(numWallets, eventsPerWallet);
    }

    private BigDecimal calculateBalanceFromEvents(Long walletId) {
        BigDecimal balance = BigDecimal.ZERO;
        List<WalletEvent> events = walletEventRepository.findByWalletIdOrderByCreatedAtAsc(walletId);
        
        for (WalletEvent event : events) {
            switch (event.getType()) {
                case WALLET_CREATED:
                case DEPOSIT:
                case TRANSFER_RECEIVED:
                    balance = balance.add(event.getAmount());
                    break;
                case WITHDRAW:
                case TRANSFER_SENT:
                case PAYMENT:
                    balance = balance.subtract(event.getAmount());
                    break;
                case PAYMENT_REFUND:
                    balance = balance.add(event.getAmount());
                    break;
            }
        }
        
        return balance.max(BigDecimal.ZERO);
    }
}
