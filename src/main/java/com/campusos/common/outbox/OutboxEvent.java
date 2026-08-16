package com.campusos.common.outbox;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Transactional outbox entry.
 *
 * <p>Rows are written inside the same MySQL transaction as the business operation,
 * then the {@link OutboxRelayJob} reads unpublished rows and forwards them to RabbitMQ,
 * guaranteeing at-least-once delivery without the dual-write race condition.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "outbox_events")
public class OutboxEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String eventType;

    @Column(nullable = false, length = 80)
    private String aggregateType;

    @Column(length = 80)
    private String aggregateId;

    /** Pre-computed RabbitMQ routing key so the relay job is stateless. */
    @Column(nullable = false, length = 200)
    private String routingKey;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String payloadJson;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    /** Null until successfully published. */
    private Instant publishedAt;

    /** Number of failed delivery attempts (for back-off logic). */
    @Column(nullable = false)
    @Builder.Default
    private int attempts = 0;

    @Column(columnDefinition = "TEXT")
    private String lastError;

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
}
