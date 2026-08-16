package com.campusos.common.outbox;

import com.campusos.config.rabbitmq.RabbitMQConfig;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Polls the outbox table and relays unpublished events to RabbitMQ.
 *
 * <p>Each row is fetched, sent to the exchange, then immediately marked as
 * published in the same local transaction.  If publishing throws, the row
 * remains unpublished and will be retried on the next cycle.  After
 * {@code maxAttempts} failures the row is skipped (but never deleted).
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OutboxRelayJob {

    private static final int MAX_ATTEMPTS = 5;

    private final OutboxEventRepository outboxEventRepository;
    private final RabbitTemplate rabbitTemplate;

    @Value("${campusos.outbox.relay-batch-size:50}")
    private int batchSize;

    @Scheduled(cron = "${campusos.outbox.relay-cron:*/10 * * * * *}")
    @Transactional
    public void relay() {
        List<OutboxEvent> pending = outboxEventRepository.findUnpublished(batchSize, MAX_ATTEMPTS);
        if (pending.isEmpty()) {
            return;
        }
        log.debug("Outbox relay: processing {} event(s)", pending.size());
        for (OutboxEvent event : pending) {
            try {
                rabbitTemplate.convertAndSend(
                        RabbitMQConfig.CAMPUS_EVENTS_EXCHANGE,
                        event.getRoutingKey(),
                        event.getPayloadJson()
                );
                event.setPublishedAt(Instant.now());
                log.debug("Outbox relayed event id={} type={}", event.getId(), event.getEventType());
            } catch (RuntimeException ex) {
                event.setAttempts(event.getAttempts() + 1);
                event.setLastError(ex.getMessage());
                log.warn("Outbox relay failed for event id={}: {} (attempt {})",
                        event.getId(), ex.getMessage(), event.getAttempts());
            }
            outboxEventRepository.save(event);
        }
    }
}
