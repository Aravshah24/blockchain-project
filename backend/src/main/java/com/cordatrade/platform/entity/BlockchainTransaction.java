package com.cordatrade.platform.entity;

import java.time.Instant;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;

@Getter
@Setter
@Document(collection = "blockchain_transactions")
public class BlockchainTransaction extends BaseAuditableEntity {

    @Indexed(unique = true)
    private String txHash;

    private String flowId;

    private String flowType;

    private String nodeName;

    private String contractType;

    private TransactionStatus status = TransactionStatus.PENDING_VALIDATION;

    private boolean notaryVerified = false;

    private String payloadJson;

    private Instant occurredAt = Instant.now();

    public enum TransactionStatus {
        PENDING_VALIDATION,
        COMMITTED,
        FINALIZED,
        REJECTED
    }
}
