package com.cordatrade.platform.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;
import org.springframework.data.mongodb.core.index.Indexed;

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

    private TradeStatus status = TradeStatus.CREATED;

    private int progress = 0;

    private String locId;

    private String blockchainHash;

    @DocumentReference
    private Institution buyerInstitution;

    @DocumentReference
    private Institution sellerInstitution;

    private String description;

    // Phase 5: Trade Timeline Transition Timestamps
    private java.time.Instant createdTime;
    private java.time.Instant approvedTime;
    private java.time.Instant locRequestedTime;
    private java.time.Instant locIssuedTime;
    private java.time.Instant shipmentStartedTime;
    private java.time.Instant shipmentDeliveredTime;
    private java.time.Instant settlementReleasedTime;
    private java.time.Instant completedTime;

    public enum TradeStatus {
        CREATED,
        TRADE_APPROVED,
        LOC_REQUESTED,
        LOC_ISSUED,
        SHIPMENT_STARTED,
        SHIPMENT_DELIVERED,
        SETTLEMENT_RELEASED,
        COMPLETED,
        REJECTED,
        ACTIVE
    }

    public String getContractNumber() {
        return contractNumber;
    }

    public void setContractNumber(String contractNumber) {
        this.contractNumber = contractNumber;
    }

    public String getImporterName() {
        return importerName;
    }

    public void setImporterName(String importerName) {
        this.importerName = importerName;
    }

    public String getExporterName() {
        return exporterName;
    }

    public void setExporterName(String exporterName) {
        this.exporterName = exporterName;
    }

    public String getProductDetails() {
        return productDetails;
    }

    public void setProductDetails(String productDetails) {
        this.productDetails = productDetails;
    }

    public BigDecimal getShipmentValue() {
        return shipmentValue;
    }

    public void setShipmentValue(BigDecimal shipmentValue) {
        this.shipmentValue = shipmentValue;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public void setInvoiceNumber(String invoiceNumber) {
        this.invoiceNumber = invoiceNumber;
    }

    public String getFinancingBank() {
        return financingBank;
    }

    public void setFinancingBank(String financingBank) {
        this.financingBank = financingBank;
    }

    public String getSettlementBank() {
        return settlementBank;
    }

    public void setSettlementBank(String settlementBank) {
        this.settlementBank = settlementBank;
    }

    public LocalDate getShipmentDeadline() {
        return shipmentDeadline;
    }

    public void setShipmentDeadline(LocalDate shipmentDeadline) {
        this.shipmentDeadline = shipmentDeadline;
    }

    public TradeStatus getStatus() {
        return status;
    }

    public void setStatus(TradeStatus status) {
        this.status = status;
    }

    public int getProgress() {
        return progress;
    }

    public void setProgress(int progress) {
        this.progress = progress;
    }

    public String getLocId() {
        return locId;
    }

    public void setLocId(String locId) {
        this.locId = locId;
    }

    public String getBlockchainHash() {
        return blockchainHash;
    }

    public void setBlockchainHash(String blockchainHash) {
        this.blockchainHash = blockchainHash;
    }

    public Institution getBuyerInstitution() {
        return buyerInstitution;
    }

    public void setBuyerInstitution(Institution buyerInstitution) {
        this.buyerInstitution = buyerInstitution;
    }

    public Institution getSellerInstitution() {
        return sellerInstitution;
    }

    public void setSellerInstitution(Institution sellerInstitution) {
        this.sellerInstitution = sellerInstitution;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public java.time.Instant getCreatedTime() {
        return createdTime;
    }

    public void setCreatedTime(java.time.Instant createdTime) {
        this.createdTime = createdTime;
    }

    public java.time.Instant getApprovedTime() {
        return approvedTime;
    }

    public void setApprovedTime(java.time.Instant approvedTime) {
        this.approvedTime = approvedTime;
    }

    public java.time.Instant getLocRequestedTime() {
        return locRequestedTime;
    }

    public void setLocRequestedTime(java.time.Instant locRequestedTime) {
        this.locRequestedTime = locRequestedTime;
    }

    public java.time.Instant getLocIssuedTime() {
        return locIssuedTime;
    }

    public void setLocIssuedTime(java.time.Instant locIssuedTime) {
        this.locIssuedTime = locIssuedTime;
    }

    public java.time.Instant getShipmentStartedTime() {
        return shipmentStartedTime;
    }

    public void setShipmentStartedTime(java.time.Instant shipmentStartedTime) {
        this.shipmentStartedTime = shipmentStartedTime;
    }

    public java.time.Instant getShipmentDeliveredTime() {
        return shipmentDeliveredTime;
    }

    public void setShipmentDeliveredTime(java.time.Instant shipmentDeliveredTime) {
        this.shipmentDeliveredTime = shipmentDeliveredTime;
    }

    public java.time.Instant getSettlementReleasedTime() {
        return settlementReleasedTime;
    }

    public void setSettlementReleasedTime(java.time.Instant settlementReleasedTime) {
        this.settlementReleasedTime = settlementReleasedTime;
    }

    public java.time.Instant getCompletedTime() {
        return completedTime;
    }

    public void setCompletedTime(java.time.Instant completedTime) {
        this.completedTime = completedTime;
    }
}
