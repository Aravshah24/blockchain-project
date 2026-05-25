package com.cordatrade.platform.entity;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;

@Getter
@Setter
@Document(collection = "institutions")
public class Institution extends BaseAuditableEntity {

    @Indexed(unique = true)
    private String name;

    @Indexed(unique = true)
    private String bic;

    private String institutionType;

    private String nodeAddress;

    private String rpcUsername;

    private boolean active = true;
}
