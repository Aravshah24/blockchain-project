package com.cordatrade.platform.controller;

import com.cordatrade.platform.dto.AuthDtos.ApiResponse;
import com.cordatrade.platform.entity.ShipmentTrackingRecord;
import com.cordatrade.platform.service.ShipmentService;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/shipment")
public class ShipmentController {

    private final ShipmentService shipmentService;

    public ShipmentController(ShipmentService shipmentService) {
        this.shipmentService = shipmentService;
    }

    @PostMapping("/update")
    public ResponseEntity<ApiResponse<Map<String, Object>>> update(@RequestBody ShipmentTrackingRecord request, Authentication authentication) {
        ShipmentTrackingRecord shipment = shipmentService.updateShipment(request, authentication.getName());
        return ResponseEntity.ok(new ApiResponse<>(true, "Shipment updated", Instant.now(), shipmentService.toCompactResponse(shipment)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> list(Authentication authentication) {
        List<Map<String, Object>> shipments = shipmentService.listShipments(authentication.getName()).stream().map(shipmentService::toCompactResponse).toList();
        return ResponseEntity.ok(new ApiResponse<>(true, "Shipments", Instant.now(), shipments));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> get(@PathVariable String id, Authentication authentication) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Shipment", Instant.now(), shipmentService.toCompactResponse(shipmentService.getShipment(id, authentication.getName()))));
    }
}
