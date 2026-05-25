package com.cordatrade.platform.controller;

import com.cordatrade.platform.dto.AuthDtos.ApiResponse;
import com.cordatrade.platform.entity.FraudAlert;
import com.cordatrade.platform.service.FraudService;
import java.math.BigDecimal;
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

/**
 * REST controller for fraud detection and alert management.
 * Supports listing alerts, running fraud checks, and managing investigation/resolution workflows.
 */
@RestController
@RequestMapping("/fraud")
public class FraudController {

    private final FraudService fraudService;

    public FraudController(FraudService fraudService) {
        this.fraudService = fraudService;
    }

    /** GET /api/fraud/alerts — list all fraud alerts */
    @GetMapping("/alerts")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> alerts() {
        List<Map<String, Object>> alerts = fraudService.listAlerts().stream().map(fraudService::toCompactResponse).toList();
        return ResponseEntity.ok(new ApiResponse<>(true, "Fraud alerts", Instant.now(), alerts));
    }

    /** GET /api/fraud/alerts/{id} — get single fraud alert by ID */
    @GetMapping("/alerts/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> alertById(@PathVariable String id) {
        FraudAlert alert = fraudService.getAlertById(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Fraud alert", Instant.now(), fraudService.toCompactResponse(alert)));
    }

    /** POST /api/fraud/check — run automated fraud scoring on a transaction */
    @PostMapping("/check")
    public ResponseEntity<ApiResponse<Map<String, Object>>> check(
        @RequestBody Map<String, Object> request,
        Authentication authentication
    ) {
        String invoiceNumber = (String) request.get("invoiceNumber");
        BigDecimal amount = request.get("amount") == null
            ? null
            : new BigDecimal(request.get("amount").toString().replace("$", "").replace(",", ""));
        String shipmentId = (String) request.get("shipmentId");
        String settlementRef = (String) request.get("settlementRef");
        FraudAlert alert = fraudService.checkFraud(invoiceNumber, amount, shipmentId, settlementRef, authentication.getName());
        return ResponseEntity.ok(new ApiResponse<>(true, "Fraud check complete", Instant.now(), fraudService.toCompactResponse(alert)));
    }

    /** POST /api/fraud/{id}/investigate — mark an alert as under investigation */
    @PostMapping("/{id}/investigate")
    public ResponseEntity<ApiResponse<Map<String, Object>>> investigate(
        @PathVariable String id,
        @RequestBody Map<String, String> request,
        Authentication authentication
    ) {
        FraudAlert alert = fraudService.investigate(id, request.getOrDefault("notes", ""), authentication.getName());
        return ResponseEntity.ok(new ApiResponse<>(true, "Alert under investigation", Instant.now(), fraudService.toCompactResponse(alert)));
    }

    /** POST /api/fraud/{id}/resolve — resolve a fraud alert */
    @PostMapping("/{id}/resolve")
    public ResponseEntity<ApiResponse<Map<String, Object>>> resolve(
        @PathVariable String id,
        @RequestBody Map<String, String> request,
        Authentication authentication
    ) {
        FraudAlert alert = fraudService.resolve(id, request.getOrDefault("resolution", "Resolved"), authentication.getName());
        return ResponseEntity.ok(new ApiResponse<>(true, "Alert resolved", Instant.now(), fraudService.toCompactResponse(alert)));
    }
}
