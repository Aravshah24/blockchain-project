package com.cordatrade.platform.repository;

import com.cordatrade.platform.entity.Settlement;
import com.cordatrade.platform.entity.Settlement.SettlementStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SettlementRepository extends MongoRepository<Settlement, String> {

    Optional<Settlement> findBySettlementNumber(String settlementNumber);

    List<Settlement> findByStatus(SettlementStatus status);

    List<Settlement> findByFromBankOrToBank(String fromBank, String toBank);

    List<Settlement> findByInitiatedBy(String email);

    boolean existsBySettlementNumber(String settlementNumber);
}
