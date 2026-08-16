package com.campusos.modules.placements.mongo.repository;

import com.campusos.modules.placements.mongo.document.PlacementDriveMetadata;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface PlacementDriveMetadataRepository extends MongoRepository<PlacementDriveMetadata, String> {
}
