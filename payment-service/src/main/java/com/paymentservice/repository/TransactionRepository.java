package com.paymentservice.repository;

import com.paymentservice.model.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    
    Optional<Transaction> findByTransactionRef(String transactionRef);
    
    Page<Transaction> findByWalletCode(String walletCode, Pageable pageable);
    
    List<Transaction> findByPhoneNumber(String phoneNumber);
    
    List<Transaction> findByStatus(Transaction.TransactionStatus status);
    
    List<Transaction> findByWalletCodeAndStatus(String walletCode, Transaction.TransactionStatus status);
    
    List<Transaction> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    long countByWalletCodeAndStatus(String walletCode, Transaction.TransactionStatus status);
}
