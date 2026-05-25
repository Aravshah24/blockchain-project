package com.cordatrade.platform.service;

import com.cordatrade.platform.entity.BlockchainTransaction;
import com.cordatrade.platform.entity.TradeContract;
import com.cordatrade.platform.entity.TradeContract.TradeStatus;
import com.cordatrade.platform.exception.ResourceNotFoundException;
import com.cordatrade.platform.repository.TradeContractRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * Trade contract lifecycle management with Corda TradeCreationFlow integration.
 * Every significant state change is audited and triggers a real-time notification.
 */
@Service
public class TradeService {

    private final TradeContractRepository tradeContractRepository;
    private final CordaLedgerService cordaLedgerService;
    private final AuditService auditService;
    private final NotificationService notificationService;

    public TradeService(
        TradeContractRepository tradeContractRepository,
        CordaLedgerService cordaLedgerService,
        AuditService auditService,
        NotificationService notificationService
    ) {
        this.tradeContractRepository = tradeContractRepository;
        this.cordaLedgerService = cordaLedgerService;
        this.auditService = auditService;
        this.notificationService = notificationService;
    }

    /**
     * Creates a trade contract and triggers the Corda TradeCreationFlow.
     * Sets blockchain hash from the returned flow result and moves status to ACTIVE.
     */
    public TradeContract createTrade(TradeContract request, String actorEmail) {
        TradeContract trade = request;
        trade.setContractNumber(trade.getContractNumber() != null && !trade.getContractNumber().isBlank()
            ? trade.getContractNumber()
            : "TRA-" + Instant.now().toEpochMilli());
        trade.setStatus(TradeStatus.PENDING_APPROVAL);
        trade.setProgress(25);
        trade.setShipmentValue(trade.getShipmentValue() == null ? BigDecimal.ZERO : trade.getShipmentValue());
        trade.prePersist();
        TradeContract saved = tradeContractRepository.save(trade);

        // Invoke Corda TradeCreationFlow and record the blockchain transaction
        BlockchainTransaction tx = cordaLedgerService.recordFlowStart(
            "TradeCreationFlow",
            "TradeFinanceContract",
            saved.getFinancingBank() != null ? saved.getFinancingBank() : "corda-node-01",
            Map.of("contractNumber", saved.getContractNumber(), "tradeId", saved.getId().toString())
        );
        saved.setBlockchainHash(tx.getTxHash());
        saved.setProgress(50);
        saved.setStatus(TradeStatus.ACTIVE);
        saved.preUpdate();

        auditService.record("TRADE_CREATE", actorEmail, "TradeContract",
            saved.getId().toString(), "SUCCESS", "Trade created and flow started", null);
        notificationService.createNotification(
            actorEmail, "TRADE_CREATED",
            "Trade contract " + saved.getContractNumber() + " created successfully",
            saved.getId().toString()
        );
        return tradeContractRepository.save(saved);
    }

    public List<TradeContract> listTrades() {
        return tradeContractRepository.findAll();
    }

    public TradeContract getTrade(String id) {
        return tradeContractRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Trade contract not found"));
    }

    public TradeContract updateTrade(String id, TradeContract updates) {
        TradeContract trade = getTrade(id);
        if (updates.getImporterName() != null) trade.setImporterName(updates.getImporterName());
        if (updates.getExporterName() != null) trade.setExporterName(updates.getExporterName());
        if (updates.getProductDetails() != null) trade.setProductDetails(updates.getProductDetails());
        if (updates.getShipmentValue() != null) trade.setShipmentValue(updates.getShipmentValue());
        if (updates.getInvoiceNumber() != null) trade.setInvoiceNumber(updates.getInvoiceNumber());
        if (updates.getFinancingBank() != null) trade.setFinancingBank(updates.getFinancingBank());
        if (updates.getSettlementBank() != null) trade.setSettlementBank(updates.getSettlementBank());
        if (updates.getShipmentDeadline() != null) trade.setShipmentDeadline(updates.getShipmentDeadline());
        if (updates.getLocId() != null) trade.setLocId(updates.getLocId());
        if (updates.getDescription() != null) trade.setDescription(updates.getDescription());
        trade.preUpdate();
        return tradeContractRepository.save(trade);
    }

    public TradeContract approveTrade(String id, String actorEmail) {
        TradeContract trade = getTrade(id);
        trade.setStatus(TradeStatus.APPROVED);
        trade.setProgress(100);
        trade.preUpdate();
        auditService.record("TRADE_APPROVE", actorEmail, "TradeContract",
            trade.getId().toString(), "SUCCESS", "Trade approved", null);
        notificationService.createNotification(
            actorEmail, "TRADE_APPROVED",
            "Trade contract " + trade.getContractNumber() + " has been approved",
            trade.getId().toString()
        );
        return tradeContractRepository.save(trade);
    }

    public TradeContract rejectTrade(String id, String reason, String actorEmail) {
        TradeContract trade = getTrade(id);
        trade.setStatus(TradeStatus.REJECTED);
        trade.setDescription((trade.getDescription() == null ? "" : trade.getDescription())
            + " | Rejection reason: " + reason);
        trade.preUpdate();
        auditService.record("TRADE_REJECT", actorEmail, "TradeContract",
            trade.getId().toString(), "SUCCESS", reason, null);
        notificationService.createNotification(
            actorEmail, "TRADE_REJECTED",
            "Trade contract " + trade.getContractNumber() + " was rejected: " + reason,
            trade.getId().toString()
        );
        return tradeContractRepository.save(trade);
    }

    public Map<String, Object> toCompactResponse(TradeContract trade) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", trade.getContractNumber());
        response.put("uuid", trade.getId().toString());
        response.put("importer", trade.getImporterName());
        response.put("exporter", trade.getExporterName());
        response.put("productDetails", trade.getProductDetails());
        response.put("shipmentValue", trade.getShipmentValue() == null ? null : "$" + trade.getShipmentValue());
        response.put("currency", trade.getCurrency());
        response.put("invoiceNumber", trade.getInvoiceNumber());
        response.put("financingBank", trade.getFinancingBank());
        response.put("settlementBank", trade.getSettlementBank());
        response.put("shipmentDeadline", trade.getShipmentDeadline());
        response.put("locId", trade.getLocId());
        response.put("status", trade.getStatus().name().replace('_', ' '));
        response.put("progress", trade.getProgress());
        response.put("createdAt", trade.getCreatedAt());
        response.put("blockchainHash", trade.getBlockchainHash());
        response.put("description", trade.getDescription());
        return response;
    }
}
