package com.campusos.admin.mongo.repository;

import com.campusos.admin.mongo.document.AuditEvent;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AuditEventRepository extends MongoRepository<AuditEvent, String> {
}
