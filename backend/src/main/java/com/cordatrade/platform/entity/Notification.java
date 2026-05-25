package com.cordatrade.platform.entity;

import java.time.Instant;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;

@Getter
@Setter
@Document(collection = "notifications")
public class Notification extends BaseAuditableEntity {

    @Indexed
    private String recipientEmail;

    private String title;

    private String message;

    @Indexed
    private boolean readFlag = false;

    private String category;

    private String referenceId;

    private Instant createdAtMoment = Instant.now();
}
