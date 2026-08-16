package com.campusos.modules.hostel.mongo.document;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Getter
@Setter
@Document(collection = "hostel_complaint_details")
public class ComplaintDetail {

    @Id
    private String id;

    private Long complaintId;

    private String richText;

    private List<Map<String, Object>> attachments;

    private Instant updatedAt;
}
