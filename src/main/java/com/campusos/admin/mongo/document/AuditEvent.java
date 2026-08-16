package com.campusos.admin.mongo.document;

import java.time.Instant;
import java.util.Map;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Getter
@Setter
@Builder
@Document(collection = "audit_events")
public class AuditEvent {

    @Id
    private String id;

    private String actor;
    private Long userId;
    private String roles;
    private String action;
    private String aggregateType;
    private String aggregateId;
    private String ipAddress;
    private String userAgent;
    private Map<String, Object> oldValues;
    private Map<String, Object> newValues;
    private Instant occurredAt;
}
