package com.paymentservice.repository;

import com.paymentservice.model.FactureWoyafal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FactureWoyafalRepository extends JpaRepository<FactureWoyafal, Long> {
    
    Optional<FactureWoyafal> findByReference(String reference);
    
    List<FactureWoyafal> findByWalletCode(String walletCode);
    
    List<FactureWoyafal> findByWalletCodeAndServiceType(String walletCode, FactureWoyafal.ServiceType serviceType);
    
    List<FactureWoyafal> findByWalletCodeAndStatus(String walletCode, FactureWoyafal.FactureStatus status);
    
    List<FactureWoyafal> findByCustomerId(String customerId);
    
    Optional<FactureWoyafal> findByMeterNumber(String meterNumber);
}
