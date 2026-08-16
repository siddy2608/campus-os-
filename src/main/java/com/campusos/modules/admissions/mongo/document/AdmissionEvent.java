package com.campusos.modules.admissions.mongo.document;

import java.time.Instant;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "admission_events")
public class AdmissionEvent {

    @Id
    private String id;

    @Indexed
    private String eventType;

    @Indexed
    private String applicationId;

    private Map<String, Object> payload;

    private Instant occurredAt;
}
