package examen.ism.pattern.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import examen.ism.pattern.model.Wallet;

import java.util.Optional;

@Repository
public interface IWalletRepository extends JpaRepository<Wallet, Long> {

    Optional<Wallet> findByOwner_PhoneNumber(String phoneNumber);

    Optional<Wallet> findByCode(String code);
}
