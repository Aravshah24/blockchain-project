package com.cordatrade.platform.entity;

import java.time.Instant;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;
import org.springframework.data.mongodb.core.index.Indexed;

@Getter
@Setter
@Document(collection = "refresh_tokens")
public class RefreshToken extends BaseAuditableEntity {

    @Indexed(unique = true)
    private String token;

    @DocumentReference
    private PlatformUser user;

    private Instant expiresAt;

    private boolean revoked = false;
}
