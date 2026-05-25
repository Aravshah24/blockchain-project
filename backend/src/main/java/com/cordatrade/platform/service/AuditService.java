package com.cordatrade.platform.service;

import com.cordatrade.platform.entity.AuditLog;
import com.cordatrade.platform.exception.ResourceNotFoundException;
import com.cordatrade.platform.repository.AuditLogRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

/**
 * Audit logging service. Records all significant platform events for compliance and traceability.
 * Every trade, LoC, fraud check, settlement, and auth action should call record().
 */
@Service
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    /**
     * Records an audit event.
     *
     * @param action     short code e.g. TRADE_CREATE, FRAUD_CHECK, LOGIN
     * @param actorEmail user who triggered the event
     * @param entityType entity domain e.g. TradeContract, Settlement
     * @param entityId   ID of the affected entity
     * @param status     SUCCESS or FAILURE
     * @param details    human-readable description
     * @param ipAddress  optional remote IP from request context
     */
    public AuditLog record(
        String action, String actorEmail, String entityType,
        String entityId, String status, String details, String ipAddress
    ) {
        AuditLog auditLog = new AuditLog();
        auditLog.setAction(action);
        auditLog.setActorEmail(actorEmail);
        auditLog.setEntityType(entityType);
        auditLog.setEntityId(entityId);
        auditLog.setStatus(status);
        auditLog.setDetails(details);
        auditLog.setIpAddress(ipAddress);
        auditLog.prePersist();
        return auditLogRepository.save(auditLog);
    }

    public List<AuditLog> getLogs() {
        return auditLogRepository.findAll(Sort.by(Sort.Direction.DESC, "timestamp"));
    }

    public AuditLog getLogById(String id) {
        return auditLogRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Audit log not found"));
    }

    /**
     * Exports all audit logs as a CSV string for compliance download.
     * Returns headers + one row per log entry ordered by most recent.
     */
    public String exportToCsv() {
        List<AuditLog> logs = getLogs();
        StringBuilder sb = new StringBuilder();
        sb.append("id,action,actorEmail,entityType,entityId,status,details,ipAddress,timestamp\n");
        for (AuditLog log : logs) {
            sb.append(csvEscape(log.getId() == null ? "" : log.getId().toString())).append(",");
            sb.append(csvEscape(log.getAction())).append(",");
            sb.append(csvEscape(log.getActorEmail())).append(",");
            sb.append(csvEscape(log.getEntityType())).append(",");
            sb.append(csvEscape(log.getEntityId())).append(",");
            sb.append(csvEscape(log.getStatus())).append(",");
            sb.append(csvEscape(log.getDetails())).append(",");
            sb.append(csvEscape(log.getIpAddress())).append(",");
            sb.append(csvEscape(log.getTimestamp() == null ? "" : log.getTimestamp().toString())).append("\n");
        }
        return sb.toString();
    }

    private String csvEscape(String value) {
        if (value == null) return "";
        // Wrap in quotes if contains comma, newline or quote
        if (value.contains(",") || value.contains("\n") || value.contains("\"")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
