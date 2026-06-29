package com.paymentservice.repository;

import com.paymentservice.model.UnitePaiement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UnitePaiementRepository extends JpaRepository<UnitePaiement, Long> {
    
    Optional<UnitePaiement> findByWalletCodeAndServiceProviderAndPeriod(
            String walletCode, 
            UnitePaiement.ServiceProvider serviceProvider, 
            String period
    );
    
    List<UnitePaiement> findByWalletCode(String walletCode);
    
    List<UnitePaiement> findByWalletCodeAndServiceProvider(
            String walletCode, 
            UnitePaiement.ServiceProvider serviceProvider
    );
    
    List<UnitePaiement> findByServiceProviderAndPeriod(
            UnitePaiement.ServiceProvider serviceProvider, 
            String period
    );
    
    List<UnitePaiement> findByPaymentStatus(UnitePaiement.PaymentStatus status);
    
    List<UnitePaiement> findByWalletCodeAndPaymentStatus(
            String walletCode, 
            UnitePaiement.PaymentStatus status
    );
}
