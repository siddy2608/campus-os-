package com.campusos.modules.fees.mongo.repository;

import com.campusos.modules.fees.mongo.document.FeeEvent;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface FeeEventRepository extends MongoRepository<FeeEvent, String> {
}
