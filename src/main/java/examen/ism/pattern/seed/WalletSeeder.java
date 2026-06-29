package examen.ism.pattern.seed;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * WalletSeeder : Classe responsable du seeding des données de test
 * Respecte le SRP (Single Responsibility Principle)
 * Génère les Users, Wallets, et WalletEvents en batch pour la performance
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WalletSeeder {

    private final JdbcTemplate jdbcTemplate;
    private static final Random RANDOM = new Random();
    private static final int BATCH_SIZE = 1000;

    public void seed(int numWallets, int eventsPerWallet) {
        long startTime = System.currentTimeMillis();
        log.info("🌱 Starting database seeding: {} wallets, {} events per wallet", numWallets, eventsPerWallet);

        try {
            // Étape 1: Créer les utilisateurs
            seedUsers(numWallets);

            // Étape 2: Créer les portefeuilles
            seedWallets(numWallets);

            // Étape 3: Créer les événements de transaction
            seedWalletEvents(numWallets, eventsPerWallet);

            long duration = System.currentTimeMillis() - startTime;
            log.info("✅ Database seeding completed in {} ms", duration);
        } catch (Exception e) {
            log.error("❌ Error during seeding: ", e);
            throw new RuntimeException("Seeding failed", e);
        }
    }

    private void seedUsers(int numWallets) {
        log.info("Seeding {} users...", numWallets);
        String sql = "INSERT INTO users (email, phone_number, profile_picture_url) VALUES (?, ?, ?)";
        
        List<Object[]> batch = new ArrayList<>();
        for (int i = 1; i <= numWallets; i++) {
            String phone = "+22177" + String.format("%07d", i);
            String email = "client" + i + "@badwallet.com";
            batch.add(new Object[]{email, phone, null});

            if (i % BATCH_SIZE == 0) {
                executeBatch(sql, batch);
                batch.clear();
            }
        }

        if (!batch.isEmpty()) {
            executeBatch(sql, batch);
        }
        log.info("✓ Users created: {}", numWallets);
    }

    private void seedWallets(int numWallets) {
        log.info("Seeding {} wallets...", numWallets);
        String sql = "INSERT INTO wallets (user_id, code, phone_number, currency, balance, created_at) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        
        List<Object[]> batch = new ArrayList<>();
        for (int i = 1; i <= numWallets; i++) {
            String phone = "+22177" + String.format("%07d", i);
            String code = "WLT-" + String.format("%07d", i);
            BigDecimal initialBalance = new BigDecimal("50000");

            batch.add(new Object[]{
                    i,                      // user_id
                    code,                   // code
                    phone,                  // phone_number
                    "XOF",                  // currency
                    initialBalance,         // balance
                    LocalDateTime.now()     // created_at
            });

            if (i % BATCH_SIZE == 0) {
                executeBatch(sql, batch);
                batch.clear();
            }
        }

        if (!batch.isEmpty()) {
            executeBatch(sql, batch);
        }
        log.info("✓ Wallets created: {}", numWallets);
    }

    private void seedWalletEvents(int numWallets, int eventsPerWallet) {
        log.info("Seeding {} wallet events ({} per wallet)...", numWallets * eventsPerWallet, eventsPerWallet);
        String sql = "INSERT INTO wallet_events (wallet_id, type, amount, status, created_at) " +
                "VALUES (?, ?, ?, ?, ?)";

        List<Object[]> batch = new ArrayList<>();
        int eventCount = 0;

        for (int walletId = 1; walletId <= numWallets; walletId++) {
            // Créer les événements WALLET_CREATED
            batch.add(new Object[]{
                    walletId,
                    "WALLET_CREATED",
                    BigDecimal.ZERO,
                    "SUCCESS",
                    LocalDateTime.now()
            });
            eventCount++;

            // Créer les événements de transaction (dépôts, retraits, transferts, paiements)
            for (int j = 0; j < eventsPerWallet - 1; j++) {
                String[] types = {"DEPOSIT", "WITHDRAW", "TRANSFER_SENT", "TRANSFER_RECEIVED", "PAYMENT"};
                String[] statuses = {"SUCCESS", "FAILED"};

                String type = types[RANDOM.nextInt(types.length)];
                String status = RANDOM.nextInt(100) < 90 ? "SUCCESS" : "FAILED"; // 90% success, 10% failures
                BigDecimal amount = new BigDecimal(RANDOM.nextInt(50000) + 1000);

                batch.add(new Object[]{
                        walletId,
                        type,
                        amount,
                        status,
                        LocalDateTime.now()
                });
                eventCount++;

                if (batch.size() >= BATCH_SIZE) {
                    executeBatch(sql, batch);
                    batch.clear();
                }
            }
        }

        if (!batch.isEmpty()) {
            executeBatch(sql, batch);
        }
        log.info("✓ Wallet events created: {}", eventCount);
    }

    private void executeBatch(String sql, List<Object[]> batch) {
        try {
            jdbcTemplate.batchUpdate(sql, batch);
        } catch (Exception e) {
            log.error("Error executing batch update: ", e);
            throw new RuntimeException("Batch execution failed", e);
        }
    }
}
