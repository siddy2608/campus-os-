package com.campusos.modules.admissions.mongo.repository;

import com.campusos.modules.admissions.mongo.document.AdmissionEvent;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AdmissionEventRepository extends MongoRepository<AdmissionEvent, String> {
}
