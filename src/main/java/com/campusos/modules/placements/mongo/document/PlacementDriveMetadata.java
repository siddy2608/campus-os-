package com.campusos.modules.placements.mongo.document;

import java.util.Map;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Getter
@Setter
@Document(collection = "placement_drive_metadata")
public class PlacementDriveMetadata {

    @Id
    private String id;

    private Long placementDriveId;

    private Map<String, Object> eligibilityRules;

    private Map<String, Object> applicationWorkflow;
}
