package examen.ism.pattern.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import examen.ism.pattern.model.WalletEvent;

import java.util.List;

@Repository
public interface IWalletEventRepository extends JpaRepository<WalletEvent, Long> {
    List<WalletEvent> findByWalletIdOrderByCreatedAtDesc(Long walletId);
    List<WalletEvent> findByWalletIdOrderByCreatedAtAsc(Long walletId);
}
