package com.cordatrade.platform.entity;

import java.math.BigDecimal;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;

@Getter
@Setter
@Document(collection = "invoice_financing")
public class InvoiceFinancing extends BaseAuditableEntity {

    @Indexed(unique = true)
    private String invoiceNumber;

    private String exporterName;

    private BigDecimal requestedAmount;

    private String currency = "USD";

    private String fileName;

    private String filePath;

    private FinancingStatus status = FinancingStatus.UPLOADED;

    private int riskScore = 0;

    private String authenticityStatus;

    private String blockchainHash;

    private Instant uploadedAt = Instant.now();

    public enum FinancingStatus {
        UPLOADED,
        PENDING_APPROVAL,
        APPROVED,
        REJECTED,
        VERIFIED
    }
}
