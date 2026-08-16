package com.campusos.notifications.service;

import com.campusos.admin.mongo.document.NotificationLog;
import com.campusos.admin.mongo.repository.NotificationLogRepository;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final ObjectProvider<JavaMailSender> mailSender;
    private final NotificationLogRepository notificationLogRepository;

    public void sendEmail(String recipient, String subject, String message) {
        String status = "SENT";
        try {
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setTo(recipient);
            mail.setSubject(subject);
            mail.setText(message);
            JavaMailSender sender = mailSender.getIfAvailable();
            if (sender == null) {
                status = "SKIPPED";
            } else {
                sender.send(mail);
            }
        } catch (RuntimeException ex) {
            status = "FAILED";
        }
        notificationLogRepository.save(NotificationLog.builder()
                .channel("EMAIL")
                .recipient(recipient)
                .templateKey("TEST")
                .status(status)
                .payload(Map.of("subject", subject))
                .createdAt(Instant.now())
                .build());
    }

    public List<NotificationLog> history(String recipient) {
        return notificationLogRepository.findAll().stream()
                .filter(log -> recipient == null || recipient.equalsIgnoreCase(log.getRecipient()))
                .toList();
    }
}
