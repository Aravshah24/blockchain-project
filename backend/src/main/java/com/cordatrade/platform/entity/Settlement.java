package com.cordatrade.platform.entity;

import java.math.BigDecimal;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;

@Getter
@Setter
@Document(collection = "settlements")
public class Settlement extends BaseAuditableEntity {

    @Indexed(unique = true)
    private String settlementNumber;

    private String fromBank;

    private String toBank;

    private BigDecimal amount;

    private String currency = "USD";

    private String referenceId;

    private String referenceType; // TRADE, LOC, INVOICE

    private SettlementStatus status = SettlementStatus.PENDING;

    private String blockchainHash;

    private String flowId;

    private String initiatedBy;

    private Instant settledAt;

    private String notes;

    public enum SettlementStatus {
        PENDING,
        PROCESSING,
        APPROVED,
        COMPLETED,
        FAILED,
        CANCELLED
    }
}
