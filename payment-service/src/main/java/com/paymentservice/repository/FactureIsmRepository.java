package com.paymentservice.repository;

import com.paymentservice.model.FactureIsm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


import java.util.List;
import java.util.Optional;

@Repository
public interface FactureIsmRepository extends JpaRepository<FactureIsm, Long> {
    
    Optional<FactureIsm> findByReference(String reference);
    
    List<FactureIsm> findByWalletCode(String walletCode);
    
    List<FactureIsm> findByWalletCodeAndMonth(String walletCode, String month);
    
    List<FactureIsm> findByWalletCodeAndStatus(String walletCode, FactureIsm.FactureStatus status);
    
    List<FactureIsm> findByMonthAndYear(String month, String year);
}
