package com.cordatrade.platform.service;

import com.cordatrade.platform.entity.FraudAlert;
import com.cordatrade.platform.entity.FraudAlert.AlertStatus;
import com.cordatrade.platform.entity.FraudAlert.Severity;
import com.cordatrade.platform.exception.ResourceNotFoundException;
import com.cordatrade.platform.repository.FraudAlertRepository;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * Service for automated fraud detection and alert management.
 * Implements multi-factor risk scoring based on: duplicate invoices, suspicious shipment IDs,
 * settlement anomalies, and high-value transaction flags.
 */
@Service
public class FraudService {

    private final FraudAlertRepository fraudAlertRepository;
    private final AuditService auditService;
    private final NotificationService notificationService;

    public FraudService(
        FraudAlertRepository fraudAlertRepository,
        AuditService auditService,
        NotificationService notificationService
    ) {
        this.fraudAlertRepository = fraudAlertRepository;
        this.auditService = auditService;
        this.notificationService = notificationService;
    }

    /**
     * Runs automated fraud scoring on a submitted transaction.
     * Scoring factors:
     *   +60 if invoice number already exists (duplicate)
     *   +15 if shipment ID is suspiciously short (< 8 chars)
     *   +20 if settlement reference contains "DUP" flag
     *   +10 if amount exceeds $500,000 threshold
     */
    public FraudAlert checkFraud(
        String invoiceNumber, BigDecimal amount,
        String shipmentId, String settlementRef, String actorEmail
    ) {
        int riskScore = 0;
        boolean duplicateInvoice = invoiceNumber != null && fraudAlertRepository.existsByInvoiceNumber(invoiceNumber);
        if (duplicateInvoice) riskScore += 60;
        if (shipmentId != null && shipmentId.length() < 8) riskScore += 15;
        if (settlementRef != null && settlementRef.contains("DUP")) riskScore += 20;
        if (amount != null && amount.compareTo(BigDecimal.valueOf(500000)) > 0) riskScore += 10;

        FraudAlert alert = new FraudAlert();
        alert.setAlertCode("FRAUD-" + System.currentTimeMillis());
        alert.setType(duplicateInvoice ? "Duplicate Invoice" : "Risk Review");
        alert.setInvoiceNumber(invoiceNumber);
        alert.setAmount(amount);
        alert.setRiskScore(Math.min(riskScore, 100));
        alert.setSeverity(riskToSeverity(riskScore));
        alert.setStatus(AlertStatus.FLAGGED);
        alert.setMessage(duplicateInvoice
            ? "Invoice appears to be a duplicate — potential fraud risk"
            : "Automated fraud scoring completed — risk score: " + riskScore);
        alert.prePersist();
        FraudAlert saved = fraudAlertRepository.save(alert);

        auditService.record("FRAUD_CHECK", actorEmail, "FraudAlert", saved.getId().toString(),
            "SUCCESS", "Fraud scoring executed — score=" + riskScore, null);

        // Notify actor of high-risk alerts
        if (riskScore >= 40) {
            notificationService.createNotification(
                actorEmail, "FRAUD_ALERT",
                "High-risk fraud alert detected: " + saved.getType() + " (score=" + riskScore + ")",
                saved.getId().toString()
            );
        }
        return saved;
    }

    public List<FraudAlert> listAlerts() {
        return fraudAlertRepository.findAll();
    }

    public FraudAlert getAlertById(String id) {
        return fraudAlertRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Fraud alert not found"));
    }

    public FraudAlert investigate(String alertId, String notes, String actorEmail) {
        FraudAlert alert = fraudAlertRepository.findById(alertId)
            .orElseThrow(() -> new IllegalArgumentException("Alert not found"));
        alert.setStatus(AlertStatus.UNDER_INVESTIGATION);
        alert.setNotes(notes);
        alert.preUpdate();
        auditService.record("FRAUD_INVESTIGATE", actorEmail, "FraudAlert", alert.getId().toString(),
            "SUCCESS", notes, null);
        return fraudAlertRepository.save(alert);
    }

    public FraudAlert resolve(String alertId, String resolution, String actorEmail) {
        FraudAlert alert = fraudAlertRepository.findById(alertId)
            .orElseThrow(() -> new IllegalArgumentException("Alert not found"));
        alert.setStatus(AlertStatus.RESOLVED);
        alert.setNotes(resolution);
        alert.preUpdate();
        auditService.record("FRAUD_RESOLVE", actorEmail, "FraudAlert", alert.getId().toString(),
            "SUCCESS", resolution, null);
        return fraudAlertRepository.save(alert);
    }

    public Map<String, Object> toCompactResponse(FraudAlert alert) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", alert.getId().toString());
        response.put("alertCode", alert.getAlertCode());
        response.put("type", alert.getType());
        response.put("riskScore", alert.getRiskScore());
        response.put("severity", alert.getSeverity().name().toLowerCase());
        response.put("invoiceNumber", alert.getInvoiceNumber());
        response.put("amount", alert.getAmount() == null ? null : "$" + alert.getAmount());
        response.put("message", alert.getMessage());
        response.put("notes", alert.getNotes());
        response.put("detectedAt", alert.getDetectedAt());
        response.put("status", alert.getStatus().name().replace('_', ' '));
        return response;
    }

    private Severity riskToSeverity(int score) {
        if (score >= 80) return Severity.CRITICAL;
        if (score >= 60) return Severity.HIGH;
        if (score >= 40) return Severity.MEDIUM;
        return Severity.LOW;
    }
}
