package examen.ism.pattern.repository;

import com.paymentservice.model.TransactionLog;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface TransactionLogRepository extends MongoRepository<TransactionLog, String> {
}