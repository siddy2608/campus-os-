package com.campusos.modules.exams.mongo.document;

import java.time.Instant;
import java.util.Map;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Getter
@Setter
@Document(collection = "transcript_snapshots")
public class TranscriptSnapshot {

    @Id
    private String id;

    private Long studentUserId;

    private Map<String, Object> transcriptJson;

    private Instant generatedAt;
}
