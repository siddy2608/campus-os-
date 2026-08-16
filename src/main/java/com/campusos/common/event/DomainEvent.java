package com.campusos.common.event;

import java.time.Instant;
import java.util.Map;

public record DomainEvent(
        String eventType,
        String aggregateType,
        String aggregateId,
        Map<String, Object> payload,
        Instant occurredAt
) {
}
