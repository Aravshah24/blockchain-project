package com.cordatrade.platform.entity;

import java.util.LinkedHashSet;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;
import org.springframework.data.mongodb.core.index.Indexed;

@Getter
@Setter
@Document(collection = "users")
public class PlatformUser extends BaseAuditableEntity {

    @Indexed(unique = true)
    private String email;

    private String passwordHash;

    private String fullName;

    private Role role;

    @DocumentReference
    private Institution institution;

    private boolean active = true;

    private String avatarUrl;

    private String nodeName;

    private String nodeStatus;

    private Set<String> permissions = new LinkedHashSet<>();
}
