package com.cordatrade.platform.repository;

import com.cordatrade.platform.entity.BlockchainTransaction;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface BlockchainTransactionRepository extends MongoRepository<BlockchainTransaction, String> {
    Optional<BlockchainTransaction> findByTxHash(String txHash);
    boolean existsByTxHash(String txHash);
}
