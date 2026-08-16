package com.campusos.admin.service;

import com.campusos.admin.mongo.document.NotificationLog;
import com.campusos.admin.mongo.repository.NotificationLogRepository;
import com.campusos.common.event.DomainEvent;
import com.campusos.config.rabbitmq.RabbitMQConfig;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class AdmissionCreatedListener {

    private final NotificationLogRepository notificationLogRepository;

    @RabbitListener(queues = RabbitMQConfig.ADMIN_ADMISSIONS_QUEUE)
    public void onStudentApplicationCreated(DomainEvent event) {
        if (!"STUDENT_APPLICATION_CREATED".equals(event.eventType())) {
            return;
        }
        log.info("Received admission event for application {}", event.aggregateId());
        notificationLogRepository.save(NotificationLog.builder()
                .channel("IN_APP")
                .recipient("ADMIN")
                .templateKey("admission.application.created")
                .status("QUEUED")
                .payload(event.payload())
                .createdAt(Instant.now())
                .build());
    }
}
