package com.campusos.modules.exams.mongo.repository;

import com.campusos.modules.exams.mongo.document.TranscriptSnapshot;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface TranscriptSnapshotRepository extends MongoRepository<TranscriptSnapshot, String> {
}
