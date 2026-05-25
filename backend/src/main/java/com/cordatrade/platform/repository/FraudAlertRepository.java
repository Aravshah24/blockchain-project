package com.cordatrade.platform.repository;

import com.cordatrade.platform.entity.FraudAlert;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface FraudAlertRepository extends MongoRepository<FraudAlert, String> {
    Optional<FraudAlert> findByAlertCode(String alertCode);
    boolean existsByInvoiceNumber(String invoiceNumber);
}
