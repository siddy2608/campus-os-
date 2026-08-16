package com.campusos.admin.mongo.document;

import java.time.Instant;
import java.util.Map;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Getter
@Setter
@Document(collection = "admin_events")
public class AdminEvent {

    @Id
    private String id;

    private String eventType;

    private Map<String, Object> payload;

    private Instant occurredAt;
}
