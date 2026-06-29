package examen.ism.pattern.service;

import examen.ism.pattern.dto.CreateWalletRequest;
import examen.ism.pattern.dto.DepositRequest;
import examen.ism.pattern.dto.PaymentRequest;
import examen.ism.pattern.dto.TransactionResponse;
import examen.ism.pattern.dto.TransferRequest;
import examen.ism.pattern.dto.WithdrawRequest;
import examen.ism.pattern.dto.WalletResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;

/**
 * Service interface pour la gestion des portefeuilles électroniques. Définit le
 * contrat métier pour toutes les opérations de portefeuille.
 */
public interface IWalletService {

    /**
     * Crée un nouveau portefeuille avec son utilisateur associé.
     */
    WalletResponse createWallet(CreateWalletRequest request);

    /**
     * Récupère tous les portefeuilles avec pagination.
     */
    Page<WalletResponse> getAllWallets(Pageable pageable);

    /**
     * Récupère un portefeuille par son numéro de téléphone.
     */
    WalletResponse getWalletByPhoneNumber(String phoneNumber);

    /**
     * Récupère le solde actuel d'un portefeuille (calculé via Event Sourcing).
     */
    BigDecimal getBalance(String phoneNumber);

    /**
     * Effectue un dépôt sur un portefeuille.
     */
    WalletResponse deposit(Long walletId, DepositRequest request);

    /**
     * Effectue un retrait d'un portefeuille (avec frais de 1% plafonné à 5000
     * CFA).
     */
    WalletResponse withdraw(WithdrawRequest request);

    /**
     * Effectue un transfert entre deux portefeuilles.
     */
    WalletResponse transfer(TransferRequest request);

    /**
     * Paie une facture du mois en cours via le payment-service externe.
     */
    WalletResponse payInvoice(PaymentRequest request);

    /**
     * Paie plusieurs factures spécifiques via le payment-service externe.
     */
    WalletResponse payInvoices(String phoneNumber, String serviceName, List<String> factureReferences);

    /**
     * Récupère l'historique de toutes les transactions d'un portefeuille (Event
     * Stream).
     */
    List<TransactionResponse> getTransactionHistory(String phoneNumber);

    /**
     * Recalcule le solde à partir de tous les événements de portefeuille (Event
     * Sourcing).
     */
    BigDecimal calculateBalanceFromEvents(Long walletId);

    /**
     * Génère des données de test : portefeuilles et événements.
     */
    void seedDatabase(int numWallets, int eventsPerWallet);
}
