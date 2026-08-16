package com.campusos.common.event;

import com.campusos.common.outbox.OutboxEvent;
import com.campusos.common.outbox.OutboxEventRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

// Publishes domain events via the transactional outbox pattern.
// Saves events to the outbox_events table within the current transaction
// instead of sending directly to RabbitMQ to avoid dual-write race conditions.
@Slf4j
@Component
@RequiredArgsConstructor
public class DomainEventPublisher {

    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;

    // Persists event to the outbox table.
    // Must be called inside a @Transactional method.
    public void publish(DomainEvent event) {
        String routingKey = event.aggregateType().toLowerCase()
                + "." + event.eventType().toLowerCase().replace('_', '.');
        try {
            String payloadJson = objectMapper.writeValueAsString(event.payload());
            outboxEventRepository.save(OutboxEvent.builder()
                    .eventType(event.eventType())
                    .aggregateType(event.aggregateType())
                    .aggregateId(event.aggregateId())
                    .routingKey(routingKey)
                    .payloadJson(payloadJson)
                    .build());
            log.debug("Outbox event queued: type={} aggregateId={}", event.eventType(), event.aggregateId());
        } catch (JsonProcessingException ex) {
            log.error("Could not serialize outbox event payload for type={}: {}", event.eventType(), ex.getMessage());
        }
    }
}
