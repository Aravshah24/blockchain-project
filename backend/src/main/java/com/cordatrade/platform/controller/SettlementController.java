package com.cordatrade.platform.controller;

import com.cordatrade.platform.dto.AuthDtos.ApiResponse;
import com.cordatrade.platform.entity.Settlement;
import com.cordatrade.platform.service.SettlementService;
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
 * REST controller for interbank settlement operations.
 * Integrates with Corda InterbankSettlementFlow for blockchain-backed settlement recording.
 */
@RestController
@RequestMapping("/settlement")
public class SettlementController {

    private final SettlementService settlementService;

    public SettlementController(SettlementService settlementService) {
        this.settlementService = settlementService;
    }

    /** POST /api/settlement — initiate a new interbank settlement */
    @PostMapping
    public ResponseEntity<ApiResponse<Map<String, Object>>> initiate(
        @RequestBody Settlement request,
        Authentication authentication
    ) {
        Settlement settlement = settlementService.initiateSettlement(request, authentication.getName());
        return ResponseEntity.ok(new ApiResponse<>(true, "Settlement initiated", Instant.now(),
            settlementService.toCompactResponse(settlement)));
    }

    /** GET /api/settlement — list all settlements */
    @GetMapping
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> list(Authentication authentication) {
        List<Map<String, Object>> settlements = settlementService.listSettlements(authentication.getName())
            .stream().map(settlementService::toCompactResponse).toList();
        return ResponseEntity.ok(new ApiResponse<>(true, "Settlements", Instant.now(), settlements));
    }

    /** GET /api/settlement/{id} — get settlement by ID */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> get(@PathVariable String id, Authentication authentication) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Settlement", Instant.now(),
            settlementService.toCompactResponse(settlementService.getSettlement(id, authentication.getName()))));
    }

    /** POST /api/settlement/{id}/approve — approve a settlement (bank officer) */
    @PostMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<Map<String, Object>>> approve(
        @PathVariable String id,
        @RequestBody(required = false) Map<String, String> body,
        Authentication authentication
    ) {
        String bankName = body != null ? body.getOrDefault("bankName", authentication.getName()) : authentication.getName();
        Settlement approved = settlementService.approveSettlement(id, bankName, authentication.getName());
        return ResponseEntity.ok(new ApiResponse<>(true, "Settlement approved", Instant.now(),
            settlementService.toCompactResponse(approved)));
    }
}
