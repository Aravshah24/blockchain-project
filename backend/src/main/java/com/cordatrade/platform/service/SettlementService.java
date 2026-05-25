package com.cordatrade.platform.service;

import com.cordatrade.platform.entity.BlockchainTransaction;
import com.cordatrade.platform.entity.Settlement;
import com.cordatrade.platform.entity.Settlement.SettlementStatus;
import com.cordatrade.platform.exception.ResourceNotFoundException;
import com.cordatrade.platform.repository.SettlementRepository;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * Manages interbank settlement lifecycle including Corda InterbankSettlementFlow integration.
 * Each settlement triggers a Corda flow and records the resulting blockchain transaction hash.
 */
@Service
public class SettlementService {

    private final SettlementRepository settlementRepository;
    private final CordaLedgerService cordaLedgerService;
    private final AuditService auditService;
    private final NotificationService notificationService;

    public SettlementService(
        SettlementRepository settlementRepository,
        CordaLedgerService cordaLedgerService,
        AuditService auditService,
        NotificationService notificationService
    ) {
        this.settlementRepository = settlementRepository;
        this.cordaLedgerService = cordaLedgerService;
        this.auditService = auditService;
        this.notificationService = notificationService;
    }

    /**
     * Initiates a new interbank settlement.
     * Triggers InterbankSettlementFlow on the Corda network and records the tx hash.
     */
    public Settlement initiateSettlement(Settlement request, String actorEmail) {
        if (request.getSettlementNumber() == null || request.getSettlementNumber().isBlank()) {
            request.setSettlementNumber("SETL-" + Instant.now().toEpochMilli());
        }
        request.setStatus(SettlementStatus.PROCESSING);
        request.setInitiatedBy(actorEmail);
        request.prePersist();
        Settlement saved = settlementRepository.save(request);

        // Trigger Corda InterbankSettlementFlow
        BlockchainTransaction tx = cordaLedgerService.recordFlowStart(
            "InterbankSettlementFlow",
            "SettlementContract",
            saved.getFromBank() != null ? saved.getFromBank() : "corda-node-01",
            Map.of(
                "settlementNumber", saved.getSettlementNumber(),
                "settlementId", saved.getId().toString(),
                "fromBank", saved.getFromBank(),
                "toBank", saved.getToBank(),
                "amount", saved.getAmount().toPlainString(),
                "currency", saved.getCurrency()
            )
        );

        saved.setBlockchainHash(tx.getTxHash());
        saved.setFlowId(tx.getFlowId());

        auditService.record(
            "SETTLEMENT_INITIATE", actorEmail, "Settlement",
            saved.getId().toString(), "SUCCESS",
            "Settlement initiated — " + saved.getFromBank() + " → " + saved.getToBank(), null
        );
        notificationService.createNotification(
            actorEmail, "SETTLEMENT_INITIATED",
            "Settlement " + saved.getSettlementNumber() + " initiated for " + saved.getCurrency() + " " + saved.getAmount(),
            saved.getId().toString()
        );
        saved.preUpdate();
        return settlementRepository.save(saved);
    }

    public List<Settlement> listSettlements() {
        return settlementRepository.findAll();
    }

    public Settlement getSettlement(String id) {
        return settlementRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Settlement not found"));
    }

    /**
     * Approves a pending settlement — moves it to COMPLETED state and records the timestamp.
     */
    public Settlement approveSettlement(String id, String bankName, String actorEmail) {
        Settlement settlement = getSettlement(id);
        settlement.setStatus(SettlementStatus.COMPLETED);
        settlement.setSettledAt(Instant.now());
        settlement.setNotes("Approved by " + bankName + " at " + Instant.now());
        settlement.preUpdate();
        auditService.record(
            "SETTLEMENT_APPROVE", actorEmail, "Settlement",
            settlement.getId().toString(), "SUCCESS",
            "Settlement approved by " + bankName, null
        );
        notificationService.createNotification(
            actorEmail, "SETTLEMENT_APPROVED",
            "Settlement " + settlement.getSettlementNumber() + " approved by " + bankName,
            settlement.getId().toString()
        );
        return settlementRepository.save(settlement);
    }

    public Map<String, Object> toCompactResponse(Settlement s) {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("id", s.getId().toString());
        r.put("settlementNumber", s.getSettlementNumber());
        r.put("fromBank", s.getFromBank());
        r.put("toBank", s.getToBank());
        r.put("amount", s.getAmount() == null ? null : s.getCurrency() + " " + s.getAmount().toPlainString());
        r.put("currency", s.getCurrency());
        r.put("referenceId", s.getReferenceId());
        r.put("referenceType", s.getReferenceType());
        r.put("status", s.getStatus().name());
        r.put("blockchainHash", s.getBlockchainHash());
        r.put("flowId", s.getFlowId());
        r.put("initiatedBy", s.getInitiatedBy());
        r.put("settledAt", s.getSettledAt());
        r.put("notes", s.getNotes());
        r.put("createdAt", s.getCreatedAt());
        return r;
    }
}
