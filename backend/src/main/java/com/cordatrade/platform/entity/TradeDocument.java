package com.cordatrade.platform.entity;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;

@Getter
@Setter
@Document(collection = "documents")
public class TradeDocument extends BaseAuditableEntity {

    private String fileName;

    private String fileType; // INVOICE, SHIPMENT_DOC, LOC_DOC, OTHER

    private String filePath;

    private long fileSize;

    private String contentType;

    @Indexed
    private String tradeId;

    private String locId;

    private String shipmentId;

    private String uploadedBy;
}
