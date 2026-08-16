package com.campusos.admin.mongo.repository;

import com.campusos.admin.mongo.document.NotificationLog;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface NotificationLogRepository extends MongoRepository<NotificationLog, String> {
}
