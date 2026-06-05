package com.cordatrade.platform.service;

import com.cordatrade.platform.entity.BlockchainTransaction;
import com.cordatrade.platform.entity.PlatformUser;
import com.cordatrade.platform.entity.Role;
import com.cordatrade.platform.entity.TradeContract;
import com.cordatrade.platform.entity.ShipmentTrackingRecord;
import com.cordatrade.platform.entity.ShipmentTrackingRecord.ShipmentStatus;
import com.cordatrade.platform.exception.ResourceNotFoundException;
import com.cordatrade.platform.repository.PlatformUserRepository;
import com.cordatrade.platform.repository.TradeContractRepository;
import com.cordatrade.platform.repository.ShipmentTrackingRepository;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class ShipmentService {

    private final ShipmentTrackingRepository shipmentTrackingRepository;
    private final CordaLedgerService cordaLedgerService;
    private final AuditService auditService;
    private final PlatformUserRepository userRepository;
    private final TradeContractRepository tradeContractRepository;

    public ShipmentService(
        ShipmentTrackingRepository shipmentTrackingRepository,
        CordaLedgerService cordaLedgerService,
        AuditService auditService,
        PlatformUserRepository userRepository,
        TradeContractRepository tradeContractRepository
    ) {
        this.shipmentTrackingRepository = shipmentTrackingRepository;
        this.cordaLedgerService = cordaLedgerService;
        this.auditService = auditService;
        this.userRepository = userRepository;
        this.tradeContractRepository = tradeContractRepository;
    }

    private boolean checkAccess(ShipmentTrackingRecord shipment, PlatformUser actor) {
        if (actor.getRole() == Role.ADMIN || actor.getRole() == Role.SHIPPING_AGENCY) {
            return true;
        }
        String instName = actor.getInstitution() != null ? actor.getInstitution().getName() : actor.getInstitutionId();
        if (instName == null) {
            return false;
        }
        // Find trade contract linked to this shipment
        java.util.Optional<TradeContract> tradeOpt = tradeContractRepository.findAll().stream()
            .filter(t -> t.getContractNumber().equalsIgnoreCase(shipment.getOrderId()) || t.getId().toString().equalsIgnoreCase(shipment.getOrderId()))
            .findFirst();
        if (tradeOpt.isEmpty()) {
            return false;
        }
        TradeContract trade = tradeOpt.get();
        if (actor.getRole() == Role.IMPORTER) {
            return instName.equalsIgnoreCase(trade.getImporterName());
        }
        if (actor.getRole() == Role.EXPORTER) {
            return instName.equalsIgnoreCase(trade.getExporterName());
        }
        if (actor.getRole() == Role.BANK_OFFICER) {
            return instName.equalsIgnoreCase(trade.getFinancingBank()) || instName.equalsIgnoreCase(trade.getSettlementBank());
        }
        return false;
    }

    public ShipmentTrackingRecord updateShipment(ShipmentTrackingRecord request, String actorEmail) {
        ShipmentTrackingRecord shipment = request;
        if (shipment.getShipmentNumber() == null || shipment.getShipmentNumber().isBlank()) {
            shipment.setShipmentNumber("SHIP-" + Instant.now().toEpochMilli());
        }
        if (shipment.getStatus() == null) {
            shipment.setStatus(ShipmentStatus.IN_TRANSIT);
        }
        shipment.prePersist();
        ShipmentTrackingRecord saved = shipmentTrackingRepository.save(shipment);
        BlockchainTransaction tx = cordaLedgerService.recordFlowStart(
            "ShipmentVerificationFlow",
            "ShipmentTrackingContract",
            saved.getCarrier() != null ? saved.getCarrier() : "corda-node-01",
            Map.of("shipmentNumber", saved.getShipmentNumber(), "shipmentId", saved.getId().toString())
        );
        saved.setBlockchainHash(tx.getTxHash());
        saved.setStatus(ShipmentStatus.VERIFIED);
        saved.preUpdate();
        auditService.record("SHIPMENT_UPDATE", actorEmail, "ShipmentTracking", saved.getId().toString(), "SUCCESS", "Shipment updated and verified", null);
        return shipmentTrackingRepository.save(saved);
    }

    public List<ShipmentTrackingRecord> listShipments(String actorEmail) {
        PlatformUser actor = userRepository.findByEmail(actorEmail)
            .orElseThrow(() -> new ResourceNotFoundException("User not found: " + actorEmail));
        List<ShipmentTrackingRecord> allShipments = shipmentTrackingRepository.findAll();
        return allShipments.stream()
            .filter(s -> checkAccess(s, actor))
            .toList();
    }

    public ShipmentTrackingRecord getShipment(String id) {
        return shipmentTrackingRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Shipment not found"));
    }

    public ShipmentTrackingRecord getShipment(String id, String actorEmail) {
        ShipmentTrackingRecord shipment = getShipment(id);
        PlatformUser actor = userRepository.findByEmail(actorEmail)
            .orElseThrow(() -> new ResourceNotFoundException("User not found: " + actorEmail));
        if (!checkAccess(shipment, actor)) {
            throw new org.springframework.security.access.AccessDeniedException("Access denied: You do not have permissions to view this shipment");
        }
        return shipment;
    }

    public Map<String, Object> toCompactResponse(ShipmentTrackingRecord shipment) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", shipment.getShipmentNumber());
        response.put("orderId", shipment.getOrderId());
        response.put("origin", shipment.getOrigin());
        response.put("destination", shipment.getDestination());
        response.put("carrier", shipment.getCarrier());
        response.put("estimatedDelivery", shipment.getEstimatedDelivery());
        response.put("currentLocation", shipment.getCurrentLocation());
        response.put("status", shipment.getStatus().name().replace('_', ' '));
        response.put("progress", shipment.getProgress());
        response.put("timeline", shipment.getTimeline());
        response.put("blockchainHash", shipment.getBlockchainHash());
        return response;
    }
}
