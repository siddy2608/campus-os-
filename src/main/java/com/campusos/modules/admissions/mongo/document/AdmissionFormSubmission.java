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
@Document(collection = "admission_form_submissions")
public class AdmissionFormSubmission {

    @Id
    private String id;

    @Indexed(unique = true)
    private String applicationId;

    private String programCode;

    private Map<String, Object> formData;

    private Instant submittedAt;
}
