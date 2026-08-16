package com.campusos.modules.fees.mongo.document;

import java.time.Instant;
import java.util.Map;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Getter
@Setter
@Document(collection = "fee_events")
public class FeeEvent {

    @Id
    private String id;

    private String eventType;

    private String invoiceId;

    private Map<String, Object> payload;

    private Instant occurredAt;
}
