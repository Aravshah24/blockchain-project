package com.cordatrade.platform.controller;

import com.cordatrade.platform.dto.AuthDtos.ApiResponse;
import com.cordatrade.platform.entity.AuditLog;
import com.cordatrade.platform.service.AuditService;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Provides access to platform audit logs.
 * Supports listing, fetching individual logs, and CSV export.
 */
@RestController
@RequestMapping("/audit")
public class AuditController {

    private final AuditService auditService;

    public AuditController(AuditService auditService) {
        this.auditService = auditService;
    }

    /** GET /api/audit/logs — all audit logs ordered by most recent */
    @GetMapping("/logs")
    public ResponseEntity<ApiResponse<List<AuditLog>>> logs() {
        return ResponseEntity.ok(new ApiResponse<>(true, "Audit logs", Instant.now(), auditService.getLogs()));
    }

    /** GET /api/audit/logs/{id} — single audit log by ID */
    @GetMapping("/logs/{id}")
    public ResponseEntity<ApiResponse<AuditLog>> logById(@PathVariable String id) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Audit log", Instant.now(), auditService.getLogById(id)));
    }

    /**
     * GET /api/audit/logs/export — download all logs as CSV.
     * Useful for compliance reporting.
     */
    @GetMapping("/logs/export")
    public ResponseEntity<byte[]> exportLogs() {
        String csv = auditService.exportToCsv();
        byte[] bytes = csv.getBytes();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("text/csv"));
        headers.setContentDispositionFormData("attachment", "audit-logs-" + Instant.now().toEpochMilli() + ".csv");
        headers.setContentLength(bytes.length);
        return ResponseEntity.ok().headers(headers).body(bytes);
    }
}
