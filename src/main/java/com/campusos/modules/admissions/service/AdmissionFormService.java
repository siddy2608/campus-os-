package com.campusos.modules.admissions.service;

import com.campusos.common.exception.ResourceNotFoundException;
import com.campusos.modules.admissions.mongo.document.AdmissionFormSubmission;
import com.campusos.modules.admissions.mongo.repository.AdmissionFormSubmissionRepository;
import java.time.Instant;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdmissionFormService {

    private final AdmissionFormSubmissionRepository admissionFormSubmissionRepository;

    /**
     * Stores dynamic program-specific form data in MongoDB because its shape can
     * differ across admission cycles and programs.
     */
    public AdmissionFormSubmission saveFormSubmission(String applicationId, String programCode, Map<String, Object> formData) {
        return admissionFormSubmissionRepository.save(AdmissionFormSubmission.builder()
                .applicationId(applicationId)
                .programCode(programCode)
                .formData(formData == null ? Map.of() : formData)
                .submittedAt(Instant.now())
                .build());
    }

    public AdmissionFormSubmission getFormSubmissionByApplicationId(String applicationId) {
        return admissionFormSubmissionRepository.findByApplicationId(applicationId)
                .orElseThrow(() -> ResourceNotFoundException.of("Admission form submission", applicationId));
    }
}
