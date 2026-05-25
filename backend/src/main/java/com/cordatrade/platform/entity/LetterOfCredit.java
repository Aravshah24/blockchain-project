package com.cordatrade.platform.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;
import org.springframework.data.mongodb.core.index.Indexed;

@Getter
@Setter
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
}
