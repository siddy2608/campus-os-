package com.campusos.modules.admissions.mongo.repository;

import com.campusos.modules.admissions.mongo.document.AdmissionFormSubmission;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AdmissionFormSubmissionRepository extends MongoRepository<AdmissionFormSubmission, String> {

    Optional<AdmissionFormSubmission> findByApplicationId(String applicationId);
}
