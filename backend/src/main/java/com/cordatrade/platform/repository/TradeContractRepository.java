package com.cordatrade.platform.repository;

import com.cordatrade.platform.entity.TradeContract;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface TradeContractRepository extends MongoRepository<TradeContract, String> {
    Optional<TradeContract> findByContractNumber(String contractNumber);
    boolean existsByContractNumber(String contractNumber);
}
