package com.cordatrade.platform.service;

import com.cordatrade.platform.entity.BlockchainTransaction;
import com.cordatrade.platform.entity.TradeContract;
import com.cordatrade.platform.entity.TradeContract.TradeStatus;
import com.cordatrade.platform.entity.PlatformUser;
import com.cordatrade.platform.entity.Role;
import com.cordatrade.platform.entity.LetterOfCredit;
import com.cordatrade.platform.entity.LetterOfCredit.LocStatus;
import com.cordatrade.platform.entity.ShipmentTrackingRecord;
import com.cordatrade.platform.entity.ShipmentTrackingRecord.ShipmentStatus;
import com.cordatrade.platform.entity.Settlement;
import com.cordatrade.platform.entity.Settlement.SettlementStatus;
import com.cordatrade.platform.exception.ResourceNotFoundException;
import com.cordatrade.platform.repository.TradeContractRepository;
import com.cordatrade.platform.repository.PlatformUserRepository;
import com.cordatrade.platform.repository.LetterOfCreditRepository;
import com.cordatrade.platform.repository.ShipmentTrackingRepository;
import com.cordatrade.platform.repository.SettlementRepository;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * Enhanced Trade contract lifecycle management aligning to:
 * Trade -> Letter of Credit -> Shipment -> Settlement -> Completed
 */
@Service
public class TradeService {

    private final TradeContractRepository tradeContractRepository;
    private final PlatformUserRepository userRepository;
    private final LetterOfCreditRepository letterOfCreditRepository;
    private final ShipmentTrackingRepository shipmentTrackingRepository;
    private final SettlementRepository settlementRepository;
    private final CordaLedgerService cordaLedgerService;
    private final AuditService auditService;
    private final NotificationService notificationService;

    public TradeService(
        TradeContractRepository tradeContractRepository,
        PlatformUserRepository userRepository,
        LetterOfCreditRepository letterOfCreditRepository,
        ShipmentTrackingRepository shipmentTrackingRepository,
        SettlementRepository settlementRepository,
        CordaLedgerService cordaLedgerService,
        AuditService auditService,
        NotificationService notificationService
    ) {
        this.tradeContractRepository = tradeContractRepository;
        this.userRepository = userRepository;
        this.letterOfCreditRepository = letterOfCreditRepository;
        this.shipmentTrackingRepository = shipmentTrackingRepository;
        this.settlementRepository = settlementRepository;
        this.cordaLedgerService = cordaLedgerService;
        this.auditService = auditService;
        this.notificationService = notificationService;
    }

    /**
     * Helper to verify if the actor belongs to the correct institution for the given trade.
     * Implements Phase 3: Institution-Based Access
     */
    public boolean checkAccess(TradeContract trade, PlatformUser user) {
        if (user.getRole() == Role.ADMIN) {
            return true;
        }
        String instName = user.getInstitution() != null ? user.getInstitution().getName() : user.getInstitutionId();
        if (instName == null) {
            return false;
        }
        // Importer can access if they are the buyer
        if (user.getRole() == Role.IMPORTER && instName.equalsIgnoreCase(trade.getImporterName())) {
            return true;
        }
        // Exporter can access if they are the seller
        if (user.getRole() == Role.EXPORTER && instName.equalsIgnoreCase(trade.getExporterName())) {
            return true;
        }
        // Bank can access if they are financing/settling bank
        if (user.getRole() == Role.BANK_OFFICER && 
           (instName.equalsIgnoreCase(trade.getFinancingBank()) || instName.equalsIgnoreCase(trade.getSettlementBank()))) {
            return true;
        }
        // Shipping agency can access shipments
        if (user.getRole() == Role.SHIPPING_AGENCY) {
            return true;
        }
        return false;
    }

    private PlatformUser getUserByEmail(String email) {
        return userRepository.findByEmail(email)
            .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }

    /**
     * Phase 1 - Step 1: Importer creates trade
     */
    public TradeContract createTrade(TradeContract request, String actorEmail) {
        PlatformUser actor = getUserByEmail(actorEmail);
        if (actor.getRole() != Role.IMPORTER && actor.getRole() != Role.ADMIN) {
            throw new IllegalArgumentException("Only Importers can create trade contracts");
        }

        TradeContract trade = request;
        trade.setContractNumber(trade.getContractNumber() != null && !trade.getContractNumber().isBlank()
            ? trade.getContractNumber()
            : "TRA-" + Instant.now().toEpochMilli());
        
        // Enforce institution link from actor
        if (actor.getInstitution() != null) {
            trade.setImporterName(actor.getInstitution().getName());
        }

        trade.setStatus(TradeStatus.CREATED);
        trade.setProgress(12); // Step 1: Trade Created
        trade.setShipmentValue(trade.getShipmentValue() == null ? BigDecimal.ZERO : trade.getShipmentValue());
        
        // Record timeline
        trade.setCreatedTime(Instant.now());
        trade.prePersist();
        TradeContract saved = tradeContractRepository.save(trade);

        // Corda integration
        BlockchainTransaction tx = cordaLedgerService.recordFlowStart(
            "TradeCreationFlow",
            "TradeFinanceContract",
            saved.getFinancingBank() != null ? saved.getFinancingBank() : "corda-node-01",
            Map.of("contractNumber", saved.getContractNumber(), "tradeId", saved.getId().toString())
        );
        saved.setBlockchainHash(tx.getTxHash());
        saved.preUpdate();

        auditService.record("TRADE_CREATE", actorEmail, "TradeContract",
            saved.getId().toString(), "SUCCESS", "Trade contract initialized", null);
        notificationService.createNotification(
            actorEmail, "TRADE_CREATED",
            "Trade contract " + saved.getContractNumber() + " created successfully by importer",
            saved.getId().toString()
        );
        return tradeContractRepository.save(saved);
    }

    /**
     * Phase 1 - Step 2: Exporter approves trade
     */
    public TradeContract approveTrade(String id, String actorEmail) {
        PlatformUser actor = getUserByEmail(actorEmail);
        TradeContract trade = getTrade(id);
        if (!checkAccess(trade, actor)) {
            throw new org.springframework.security.access.AccessDeniedException("Access denied: You do not have permissions to access this trade");
        }
        
        if (actor.getRole() != Role.EXPORTER && actor.getRole() != Role.ADMIN) {
            throw new IllegalArgumentException("Only Exporters can approve the trade contract");
        }
        if (trade.getStatus() != TradeStatus.CREATED) {
            throw new IllegalStateException("Trade contract is not in CREATED state");
        }

        trade.setStatus(TradeStatus.TRADE_APPROVED);
        trade.setProgress(25); // Step 2: Trade Approved
        trade.setApprovedTime(Instant.now());
        trade.preUpdate();

        auditService.record("TRADE_APPROVE", actorEmail, "TradeContract",
            trade.getId().toString(), "SUCCESS", "Trade approved by exporter", null);
        notificationService.createNotification(
            actorEmail, "TRADE_APPROVED",
            "Trade contract " + trade.getContractNumber() + " approved by exporter",
            trade.getId().toString()
        );
        return tradeContractRepository.save(trade);
    }

    /**
     * Phase 1 - Step 3: Importer requests Letter of Credit
     */
    public TradeContract requestLoc(String id, String actorEmail) {
        PlatformUser actor = getUserByEmail(actorEmail);
        TradeContract trade = getTrade(id);
        if (!checkAccess(trade, actor)) {
            throw new org.springframework.security.access.AccessDeniedException("Access denied: You do not have permissions to access this trade");
        }

        if (actor.getRole() != Role.IMPORTER && actor.getRole() != Role.ADMIN) {
            throw new IllegalArgumentException("Only Importers can request Letters of Credit");
        }
        if (trade.getStatus() != TradeStatus.TRADE_APPROVED) {
            throw new IllegalStateException("Trade must be approved by the exporter before requesting Letter of Credit");
        }

        trade.setStatus(TradeStatus.LOC_REQUESTED);
        trade.setProgress(37); // Step 3: LoC Requested
        trade.setLocRequestedTime(Instant.now());
        trade.preUpdate();

        // Auto-generate a Letter of Credit record in PENDING_APPROVAL
        LetterOfCredit loc = new LetterOfCredit();
        loc.setTradeId(trade.getId());
        loc.setLocNumber("LC-" + Instant.now().toEpochMilli());
        loc.setIssuingBank(trade.getFinancingBank());
        loc.setAdvisingBank(trade.getSettlementBank());
        loc.setApplicant(trade.getImporterName());
        loc.setBeneficiary(trade.getExporterName());
        loc.setAmount(trade.getShipmentValue());
        loc.setCurrency(trade.getCurrency());
        loc.setExpiryDate(trade.getShipmentDeadline() != null ? trade.getShipmentDeadline().plusMonths(3) : LocalDate.now().plusMonths(6));
        loc.setStatus(LocStatus.PENDING_APPROVAL);
        loc.prePersist();
        LetterOfCredit savedLoc = letterOfCreditRepository.save(loc);

        trade.setLocId(savedLoc.getId());
        trade.preUpdate();

        auditService.record("LOC_REQUEST", actorEmail, "TradeContract",
            trade.getId().toString(), "SUCCESS", "Letter of Credit requested. Created record: " + savedLoc.getLocNumber(), null);
        notificationService.createNotification(
            actorEmail, "LOC_REQUESTED",
            "Letter of Credit requested for trade " + trade.getContractNumber(),
            trade.getId().toString()
        );
        return tradeContractRepository.save(trade);
    }

    /**
     * Phase 1 - Steps 4 & 5: Bank Officer evaluates and issues LoC
     * Implements Phase 4 Importer Credit/Risk Profile Checks
     */
    public TradeContract issueLoc(String id, String actorEmail) {
        PlatformUser actor = getUserByEmail(actorEmail);
        TradeContract trade = getTrade(id);
        if (!checkAccess(trade, actor)) {
            throw new org.springframework.security.access.AccessDeniedException("Access denied: You do not have permissions to access this trade");
        }

        if (actor.getRole() != Role.BANK_OFFICER && actor.getRole() != Role.ADMIN) {
            throw new IllegalArgumentException("Only Bank Officers can evaluate and issue Letters of Credit");
        }
        if (trade.getStatus() != TradeStatus.LOC_REQUESTED) {
            throw new IllegalStateException("Letter of Credit has not been requested for this trade");
        }

        // Phase 4: Risk Evaluation
        // Find importer profile
        List<PlatformUser> importers = userRepository.findAll().stream()
            .filter(u -> u.getRole() == Role.IMPORTER && u.getInstitution() != null && u.getInstitution().getName().equalsIgnoreCase(trade.getImporterName()))
            .toList();

        if (!importers.isEmpty()) {
            PlatformUser importer = importers.get(0);
            
            // Check KYC status
            if ("REJECTED".equalsIgnoreCase(importer.getKycStatus())) {
                throw new IllegalStateException("KYC validation failed: Importer profile has REJECTED KYC status");
            }
            
            // Check Credit availability
            BigDecimal limit = importer.getCreditLimit();
            BigDecimal used = importer.getCreditUsed();
            BigDecimal tradeVal = trade.getShipmentValue();
            if (limit != null && used != null && used.add(tradeVal).compareTo(limit) > 0) {
                throw new IllegalStateException("Credit limit exceeded. Limit: $" + limit + ", Used: $" + used + ", Requesting: $" + tradeVal);
            }
            
            // Update credit limit usage
            importer.setCreditUsed(used.add(tradeVal));
            userRepository.save(importer);
        }

        trade.setStatus(TradeStatus.LOC_ISSUED);
        trade.setProgress(50); // Step 4: LoC Issued
        trade.setLocIssuedTime(Instant.now());
        trade.preUpdate();

        // Update corresponding LetterOfCredit record
        if (trade.getLocId() != null) {
            letterOfCreditRepository.findById(trade.getLocId()).ifPresent(loc -> {
                loc.setStatus(LocStatus.ISSUED);
                loc.preUpdate();
                
                // Corda creation flow trigger
                BlockchainTransaction tx = cordaLedgerService.recordFlowStart(
                    "LoCCreationFlow",
                    "LetterOfCreditContract",
                    trade.getFinancingBank() != null ? trade.getFinancingBank() : "corda-node-01",
                    Map.of("locNumber", loc.getLocNumber(), "locId", loc.getId())
                );
                loc.setBlockchainHash(tx.getTxHash());
                letterOfCreditRepository.save(loc);
            });
        }

        auditService.record("LOC_ISSUE", actorEmail, "TradeContract",
            trade.getId().toString(), "SUCCESS", "Letter of Credit approved and issued", null);
        notificationService.createNotification(
            actorEmail, "LOC_APPROVED",
            "Letter of Credit issued for trade " + trade.getContractNumber(),
            trade.getId().toString()
        );
        return tradeContractRepository.save(trade);
    }

    /**
     * Phase 1 - Step 6: Exporter ships goods
     */
    public TradeContract shipGoods(String id, String shipmentNumber, String carrier, String origin, String destination, String actorEmail) {
        PlatformUser actor = getUserByEmail(actorEmail);
        TradeContract trade = getTrade(id);
        if (!checkAccess(trade, actor)) {
            throw new org.springframework.security.access.AccessDeniedException("Access denied: You do not have permissions to access this trade");
        }

        if (actor.getRole() != Role.EXPORTER && actor.getRole() != Role.ADMIN) {
            throw new IllegalArgumentException("Only Exporters can trigger shipment creation");
        }
        if (trade.getStatus() != TradeStatus.LOC_ISSUED) {
            throw new IllegalStateException("Letter of Credit must be ISSUED before shipping goods");
        }

        trade.setStatus(TradeStatus.SHIPMENT_STARTED);
        trade.setProgress(62); // Step 5: Shipment Started
        trade.setShipmentStartedTime(Instant.now());
        trade.preUpdate();

        // Create Shipment Tracking Record
        ShipmentTrackingRecord tracking = new ShipmentTrackingRecord();
        tracking.setShipmentNumber(shipmentNumber != null && !shipmentNumber.isBlank() ? shipmentNumber : "SHIP-" + Instant.now().toEpochMilli());
        tracking.setOrderId(trade.getContractNumber());
        tracking.setCarrier(carrier != null && !carrier.isBlank() ? carrier : "DHL Express");
        tracking.setOrigin(origin != null && !origin.isBlank() ? origin : "Port of Origin");
        tracking.setDestination(destination != null && !destination.isBlank() ? destination : "Port of Destination");
        tracking.setCurrentLocation(tracking.getOrigin());
        tracking.setStatus(ShipmentStatus.IN_TRANSIT);
        tracking.setProgress(20);
        tracking.prePersist();
        
        // Corda shipment tracking flow trigger
        BlockchainTransaction tx = cordaLedgerService.recordFlowStart(
            "ShipmentVerificationFlow",
            "ShipmentTrackingContract",
            tracking.getCarrier(),
            Map.of("shipmentNumber", tracking.getShipmentNumber(), "orderId", tracking.getOrderId())
        );
        tracking.setBlockchainHash(tx.getTxHash());
        shipmentTrackingRepository.save(tracking);

        auditService.record("SHIPMENT_CREATE", actorEmail, "TradeContract",
            trade.getId().toString(), "SUCCESS", "Shipment tracking record created: " + tracking.getShipmentNumber(), null);
        notificationService.createNotification(
            actorEmail, "SHIPMENT_STARTED",
            "Goods shipped under tracking " + tracking.getShipmentNumber() + " for trade " + trade.getContractNumber(),
            trade.getId().toString()
        );
        return tradeContractRepository.save(trade);
    }

    /**
     * Phase 1 - Step 7: Shipping Agency confirms delivery
     */
    public TradeContract confirmDelivery(String id, String actorEmail) {
        PlatformUser actor = getUserByEmail(actorEmail);
        TradeContract trade = getTrade(id);
        if (!checkAccess(trade, actor)) {
            throw new org.springframework.security.access.AccessDeniedException("Access denied: You do not have permissions to access this trade");
        }

        if (actor.getRole() != Role.SHIPPING_AGENCY && actor.getRole() != Role.ADMIN) {
            throw new IllegalArgumentException("Only Shipping Agencies can confirm delivery");
        }
        if (trade.getStatus() != TradeStatus.SHIPMENT_STARTED) {
            throw new IllegalStateException("Shipment must be started before confirming delivery");
        }

        trade.setStatus(TradeStatus.SHIPMENT_DELIVERED);
        trade.setProgress(75); // Step 6: Shipment Delivered
        trade.setShipmentDeliveredTime(Instant.now());
        trade.preUpdate();

        // Update corresponding ShipmentTrackingRecord status
        List<ShipmentTrackingRecord> shipments = shipmentTrackingRepository.findAll().stream()
            .filter(s -> s.getOrderId().equalsIgnoreCase(trade.getContractNumber()))
            .toList();

        for (ShipmentTrackingRecord s : shipments) {
            s.setStatus(ShipmentStatus.DELIVERED);
            s.setProgress(100);
            s.setCurrentLocation(s.getDestination());
            s.preUpdate();
            shipmentTrackingRepository.save(s);
        }

        auditService.record("SHIPMENT_DELIVER", actorEmail, "TradeContract",
            trade.getId().toString(), "SUCCESS", "Delivery confirmed by shipping carrier", null);
        notificationService.createNotification(
            actorEmail, "SHIPMENT_DELIVERED",
            "Shipment delivered successfully for trade " + trade.getContractNumber(),
            trade.getId().toString()
        );
        return tradeContractRepository.save(trade);
    }

    /**
     * Phase 1 - Step 8: Bank releases settlement
     */
    public TradeContract releaseSettlement(String id, String actorEmail) {
        PlatformUser actor = getUserByEmail(actorEmail);
        TradeContract trade = getTrade(id);
        if (!checkAccess(trade, actor)) {
            throw new org.springframework.security.access.AccessDeniedException("Access denied: You do not have permissions to access this trade");
        }

        if (actor.getRole() != Role.BANK_OFFICER && actor.getRole() != Role.ADMIN) {
            throw new IllegalArgumentException("Only Bank Officers can release settlements");
        }
        if (trade.getStatus() != TradeStatus.SHIPMENT_DELIVERED) {
            throw new IllegalStateException("Delivery must be confirmed before releasing settlement funds");
        }

        trade.setStatus(TradeStatus.SETTLEMENT_RELEASED);
        trade.setProgress(87); // Step 7: Settlement Released
        trade.setSettlementReleasedTime(Instant.now());
        trade.preUpdate();

        // Create Settlement Record
        Settlement s = new Settlement();
        s.setSettlementNumber("SETL-" + Instant.now().toEpochMilli());
        s.setFromBank(trade.getFinancingBank());
        s.setToBank(trade.getSettlementBank());
        s.setAmount(trade.getShipmentValue());
        s.setCurrency(trade.getCurrency());
        s.setReferenceId(trade.getId());
        s.setReferenceType("TRADE");
        s.setStatus(SettlementStatus.COMPLETED);
        s.setInitiatedBy(actorEmail);
        s.setSettledAt(Instant.now());
        s.prePersist();

        // Corda flow trigger for Settlement
        BlockchainTransaction tx = cordaLedgerService.recordFlowStart(
            "SettlementFlow",
            "SettlementContract",
            s.getFromBank(),
            Map.of("settlementNumber", s.getSettlementNumber(), "tradeId", trade.getId())
        );
        s.setBlockchainHash(tx.getTxHash());
        s.setFlowId(tx.getFlowId());
        settlementRepository.save(s);

        auditService.record("SETTLEMENT_RELEASE", actorEmail, "TradeContract",
            trade.getId().toString(), "SUCCESS", "Settlement released. Transaction completed: " + s.getSettlementNumber(), null);
        notificationService.createNotification(
            actorEmail, "SETTLEMENT_COMPLETED",
            "Settlement of " + trade.getCurrency() + " " + trade.getShipmentValue() + " completed for trade " + trade.getContractNumber(),
            trade.getId().toString()
        );
        return tradeContractRepository.save(trade);
    }

    /**
     * Phase 1 - Step 9: Trade marked complete
     */
    public TradeContract completeTrade(String id, String actorEmail) {
        PlatformUser actor = getUserByEmail(actorEmail);
        TradeContract trade = getTrade(id);
        if (!checkAccess(trade, actor)) {
            throw new org.springframework.security.access.AccessDeniedException("Access denied: You do not have permissions to access this trade");
        }

        if (actor.getRole() != Role.IMPORTER && actor.getRole() != Role.ADMIN) {
            throw new IllegalArgumentException("Only Importers can mark trades as complete");
        }
        if (trade.getStatus() != TradeStatus.SETTLEMENT_RELEASED) {
            throw new IllegalStateException("Settlement must be released before completing trade contract");
        }

        trade.setStatus(TradeStatus.COMPLETED);
        trade.setProgress(100); // Step 8: Completed
        trade.setCompletedTime(Instant.now());
        trade.preUpdate();

        auditService.record("TRADE_COMPLETE", actorEmail, "TradeContract",
            trade.getId().toString(), "SUCCESS", "Trade contract completed", null);
        notificationService.createNotification(
            actorEmail, "TRADE_COMPLETED",
            "Trade contract " + trade.getContractNumber() + " marked as COMPLETED by importer",
            trade.getId().toString()
        );
        return tradeContractRepository.save(trade);
    }

    /**
     * Phase 1: Rejection handler
     */
    public TradeContract rejectTrade(String id, String reason, String actorEmail) {
        PlatformUser actor = getUserByEmail(actorEmail);
        TradeContract trade = getTrade(id);
        if (!checkAccess(trade, actor)) {
            throw new org.springframework.security.access.AccessDeniedException("Access denied: You do not have permissions to access this trade");
        }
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

    public List<TradeContract> listTrades(String actorEmail) {
        PlatformUser actor = getUserByEmail(actorEmail);
        List<TradeContract> allTrades = tradeContractRepository.findAll();
        
        // Phase 3: Enforce Institutional Access filter
        return allTrades.stream()
            .filter(t -> checkAccess(t, actor))
            .toList();
    }

    public List<TradeContract> listTrades() {
        return tradeContractRepository.findAll();
    }

    public TradeContract getTrade(String id) {
        return tradeContractRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Trade contract not found: " + id));
    }

    public TradeContract getTrade(String id, String actorEmail) {
        PlatformUser actor = getUserByEmail(actorEmail);
        TradeContract trade = getTrade(id);
        
        // Phase 3: Enforce Institutional Access
        if (!checkAccess(trade, actor)) {
            throw new org.springframework.security.access.AccessDeniedException("Access denied: You do not have permissions to view this trade");
        }
        return trade;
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

    /**
     * Phase 5: Get dynamic timeline for Trade
     */
    public List<Map<String, Object>> getTradeTimeline(String id, String actorEmail) {
        TradeContract trade = getTrade(id, actorEmail);
        List<Map<String, Object>> timeline = new ArrayList<>();

        timeline.add(event("Trade Created", trade.getCreatedTime(), trade.getStatus() == TradeStatus.REJECTED ? "FAILED" : (trade.getCreatedTime() != null ? "COMPLETED" : "PENDING")));
        timeline.add(event("Trade Approved", trade.getApprovedTime(), trade.getStatus() == TradeStatus.REJECTED && trade.getApprovedTime() == null ? "FAILED" : (trade.getApprovedTime() != null ? "COMPLETED" : "PENDING")));
        timeline.add(event("LoC Requested", trade.getLocRequestedTime(), trade.getLocRequestedTime() != null ? "COMPLETED" : "PENDING"));
        timeline.add(event("LoC Issued", trade.getLocIssuedTime(), trade.getLocIssuedTime() != null ? "COMPLETED" : "PENDING"));
        timeline.add(event("Shipment Started", trade.getShipmentStartedTime(), trade.getShipmentStartedTime() != null ? "COMPLETED" : "PENDING"));
        timeline.add(event("Shipment Delivered", trade.getShipmentDeliveredTime(), trade.getShipmentDeliveredTime() != null ? "COMPLETED" : "PENDING"));
        timeline.add(event("Settlement Released", trade.getSettlementReleasedTime(), trade.getSettlementReleasedTime() != null ? "COMPLETED" : "PENDING"));
        timeline.add(event("Completed", trade.getCompletedTime(), trade.getCompletedTime() != null ? "COMPLETED" : "PENDING"));

        return timeline;
    }

    private Map<String, Object> event(String step, Instant timestamp, String status) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("step", step);
        map.put("timestamp", timestamp != null ? timestamp.toString() : null);
        map.put("status", status);
        return map;
    }

    public Map<String, Object> toCompactResponse(TradeContract trade) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", trade.getContractNumber());
        response.put("uuid", trade.getId());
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
