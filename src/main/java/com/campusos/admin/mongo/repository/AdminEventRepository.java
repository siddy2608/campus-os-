package com.campusos.admin.mongo.repository;

import com.campusos.admin.mongo.document.AdminEvent;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AdminEventRepository extends MongoRepository<AdminEvent, String> {
}
