package com.cordatrade.platform.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;
import org.springframework.data.mongodb.core.index.Indexed;

@Document(collection = "letters_of_credit")
public class LetterOfCredit extends BaseAuditableEntity {

    @Indexed(unique = true)
    private String locNumber;

    private String issuingBank;

    private String advisingBank;

    private String applicant;

    private String beneficiary;

    private BigDecimal amount;

    private String currency = "USD";

    private LocalDate expiryDate;

    private LocStatus status = LocStatus.PENDING_APPROVAL;

    private String blockchainHash;

    private List<LocTimelineEvent> timeline;

    private String tradeId;

    @DocumentReference
    private Institution institution;

    public enum LocStatus {
        PENDING_APPROVAL,
        VERIFIED,
        APPROVED,
        REJECTED,
        ISSUED
    }

    public record LocTimelineEvent(String step, String status, LocalDate date) {}

    public String getLocNumber() {
        return locNumber;
    }

    public void setLocNumber(String locNumber) {
        this.locNumber = locNumber;
    }

    public String getIssuingBank() {
        return issuingBank;
    }

    public void setIssuingBank(String issuingBank) {
        this.issuingBank = issuingBank;
    }

    public String getAdvisingBank() {
        return advisingBank;
    }

    public void setAdvisingBank(String advisingBank) {
        this.advisingBank = advisingBank;
    }

    public String getApplicant() {
        return applicant;
    }

    public void setApplicant(String applicant) {
        this.applicant = applicant;
    }

    public String getBeneficiary() {
        return beneficiary;
    }

    public void setBeneficiary(String beneficiary) {
        this.beneficiary = beneficiary;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public LocStatus getStatus() {
        return status;
    }

    public void setStatus(LocStatus status) {
        this.status = status;
    }

    public String getBlockchainHash() {
        return blockchainHash;
    }

    public void setBlockchainHash(String blockchainHash) {
        this.blockchainHash = blockchainHash;
    }

    public List<LocTimelineEvent> getTimeline() {
        return timeline;
    }

    public void setTimeline(List<LocTimelineEvent> timeline) {
        this.timeline = timeline;
    }

    public String getTradeId() {
        return tradeId;
    }

    public void setTradeId(String tradeId) {
        this.tradeId = tradeId;
    }

    public Institution getInstitution() {
        return institution;
    }

    public void setInstitution(Institution institution) {
        this.institution = institution;
    }
}
