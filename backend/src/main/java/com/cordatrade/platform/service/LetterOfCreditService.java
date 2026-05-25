package com.cordatrade.platform.service;

import com.cordatrade.platform.entity.BlockchainTransaction;
import com.cordatrade.platform.entity.LetterOfCredit;
import com.cordatrade.platform.entity.LetterOfCredit.LocStatus;
import com.cordatrade.platform.exception.ResourceNotFoundException;
import com.cordatrade.platform.repository.LetterOfCreditRepository;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * Letter of Credit lifecycle management with Corda LetterOfCreditFlow integration.
 * Every state change triggers an audit log entry and real-time notification.
 */
@Service
public class LetterOfCreditService {

    private final LetterOfCreditRepository letterOfCreditRepository;
    private final CordaLedgerService cordaLedgerService;
    private final AuditService auditService;
    private final NotificationService notificationService;

    public LetterOfCreditService(
        LetterOfCreditRepository letterOfCreditRepository,
        CordaLedgerService cordaLedgerService,
        AuditService auditService,
        NotificationService notificationService
    ) {
        this.letterOfCreditRepository = letterOfCreditRepository;
        this.cordaLedgerService = cordaLedgerService;
        this.auditService = auditService;
        this.notificationService = notificationService;
    }

    /**
     * Creates a Letter of Credit and triggers LetterOfCreditFlow on the Corda network.
     * Records the resulting blockchain hash and moves status to ISSUED.
     */
    public LetterOfCredit createLoc(LetterOfCredit request, String actorEmail) {
        LetterOfCredit loc = request;
        if (loc.getLocNumber() == null || loc.getLocNumber().isBlank()) {
            loc.setLocNumber("TT-" + LocalDate.now().getYear() + "-LC-" + System.currentTimeMillis());
        }
        loc.setStatus(LocStatus.PENDING_APPROVAL);
        loc.prePersist();
        LetterOfCredit saved = letterOfCreditRepository.save(loc);

        BlockchainTransaction tx = cordaLedgerService.recordFlowStart(
            "LetterOfCreditFlow",
            "LetterOfCreditContract",
            saved.getIssuingBank() != null ? saved.getIssuingBank() : "corda-node-01",
            Map.of("locNumber", saved.getLocNumber(), "locId", saved.getId().toString())
        );
        saved.setBlockchainHash(tx.getTxHash());
        saved.setStatus(LocStatus.ISSUED);
        saved.preUpdate();

        auditService.record("LOC_CREATE", actorEmail, "LetterOfCredit",
            saved.getId().toString(), "SUCCESS", "LOC created and flow started", null);
        notificationService.createNotification(
            actorEmail, "LOC_ISSUED",
            "Letter of Credit " + saved.getLocNumber() + " issued successfully",
            saved.getId().toString()
        );
        return letterOfCreditRepository.save(saved);
    }

    public List<LetterOfCredit> listLocs() {
        return letterOfCreditRepository.findAll();
    }

    public LetterOfCredit getLoc(String id) {
        return letterOfCreditRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Letter of Credit not found"));
    }

    public LetterOfCredit approveLoc(String id, String actorEmail) {
        LetterOfCredit loc = getLoc(id);
        loc.setStatus(LocStatus.APPROVED);
        loc.preUpdate();
        auditService.record("LOC_APPROVE", actorEmail, "LetterOfCredit",
            loc.getId().toString(), "SUCCESS", "LOC approved", null);
        notificationService.createNotification(
            actorEmail, "LOC_APPROVED",
            "Letter of Credit " + loc.getLocNumber() + " has been approved",
            loc.getId().toString()
        );
        return letterOfCreditRepository.save(loc);
    }

    public Map<String, Object> toCompactResponse(LetterOfCredit loc) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", loc.getId().toString());
        response.put("locNumber", loc.getLocNumber());
        response.put("issuingBank", loc.getIssuingBank());
        response.put("advisingBank", loc.getAdvisingBank());
        response.put("applicant", loc.getApplicant());
        response.put("beneficiary", loc.getBeneficiary());
        response.put("amount", loc.getAmount() == null ? null : "$" + loc.getAmount());
        response.put("currency", loc.getCurrency());
        response.put("expiryDate", loc.getExpiryDate());
        response.put("status", loc.getStatus().name().replace('_', ' '));
        response.put("timeline", loc.getTimeline());
        response.put("blockchainHash", loc.getBlockchainHash());
        response.put("createdAt", loc.getCreatedAt());
        return response;
    }
}
