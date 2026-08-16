package com.campusos.modules.hostel.mongo.repository;

import com.campusos.modules.hostel.mongo.document.ComplaintDetail;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ComplaintDetailRepository extends MongoRepository<ComplaintDetail, String> {
}
