package com.campusos.modules.admissions.service;

import com.campusos.modules.admissions.mongo.document.AdmissionEvent;
import com.campusos.modules.admissions.mongo.repository.AdmissionEventRepository;
import java.time.Instant;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdmissionEventService {

    private final AdmissionEventRepository admissionEventRepository;

    public AdmissionEvent record(String eventType, String applicationId, Map<String, Object> payload) {
        return admissionEventRepository.save(AdmissionEvent.builder()
                .eventType(eventType)
                .applicationId(applicationId)
                .payload(payload)
                .occurredAt(Instant.now())
                .build());
    }
}
