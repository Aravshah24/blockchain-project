package com.cordatrade.platform.service;

import com.cordatrade.platform.entity.BlockchainTransaction;
import com.cordatrade.platform.entity.ShipmentTrackingRecord;
import com.cordatrade.platform.entity.ShipmentTrackingRecord.ShipmentStatus;
import com.cordatrade.platform.exception.ResourceNotFoundException;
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

    public ShipmentService(
        ShipmentTrackingRepository shipmentTrackingRepository,
        CordaLedgerService cordaLedgerService,
        AuditService auditService
    ) {
        this.shipmentTrackingRepository = shipmentTrackingRepository;
        this.cordaLedgerService = cordaLedgerService;
        this.auditService = auditService;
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

    public List<ShipmentTrackingRecord> listShipments() {
        return shipmentTrackingRepository.findAll();
    }

    public ShipmentTrackingRecord getShipment(String id) {
        return shipmentTrackingRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Shipment not found"));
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
