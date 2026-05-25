package com.cordatrade.platform.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;
import org.springframework.data.mongodb.core.index.Indexed;

@Getter
@Setter
@Document(collection = "trade_contracts")
public class TradeContract extends BaseAuditableEntity {

    @Indexed(unique = true)
    private String contractNumber;

    private String importerName;

    private String exporterName;

    private String productDetails;

    private BigDecimal shipmentValue;

    private String currency = "USD";

    private String invoiceNumber;

    private String financingBank;

    private String settlementBank;

    private LocalDate shipmentDeadline;

    private TradeStatus status = TradeStatus.PENDING_APPROVAL;

    private int progress = 0;

    private String locId;

    private String blockchainHash;

    @DocumentReference
    private Institution buyerInstitution;

    @DocumentReference
    private Institution sellerInstitution;

    private String description;

    public enum TradeStatus {
        PENDING_APPROVAL,
        ACTIVE,
        PROCESSING,
        APPROVED,
        REJECTED,
        COMPLETED
    }
}
