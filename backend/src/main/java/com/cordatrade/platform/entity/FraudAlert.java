package com.cordatrade.platform.entity;

import java.math.BigDecimal;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;

@Getter
@Setter
@Document(collection = "fraud_alerts")
public class FraudAlert extends BaseAuditableEntity {

    @Indexed(unique = true)
    private String alertCode;

    private String type;

    private int riskScore;

    private Severity severity = Severity.LOW;

    private String invoiceNumber;

    private BigDecimal amount;

    private String message;

    private AlertStatus status = AlertStatus.FLAGGED;

    private String notes;

    private Instant detectedAt = Instant.now();

    public enum Severity {
        LOW,
        MEDIUM,
        HIGH,
        CRITICAL
    }

    public enum AlertStatus {
        FLAGGED,
        UNDER_INVESTIGATION,
        RESOLVED,
        PENDING_REVIEW
    }
}
