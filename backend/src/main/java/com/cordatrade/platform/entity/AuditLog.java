package com.cordatrade.platform.entity;

import java.time.Instant;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;

@Getter
@Setter
@Document(collection = "audit_logs")
public class AuditLog extends BaseAuditableEntity {

    @Indexed
    private String action;

    private String actorEmail;

    private String entityType;

    private String entityId;

    private String status;

    private String details;

    private String ipAddress;

    @Indexed
    private Instant timestamp = Instant.now();
}
