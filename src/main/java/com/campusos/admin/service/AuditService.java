package com.campusos.admin.service;

import com.campusos.admin.mongo.document.AuditEvent;
import com.campusos.admin.mongo.repository.AuditEventRepository;
import com.campusos.admin.mysql.entity.AuditLog;
import com.campusos.admin.mysql.repository.AuditLogRepository;
import com.campusos.auth.entity.User;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;
    private final AuditEventRepository auditEventRepository;
    private final ObjectMapper objectMapper;

    public void record(User user,
                       String action,
                       String aggregateType,
                       String aggregateId,
                       Map<String, Object> oldValues,
                       Map<String, Object> newValues,
                       HttpServletRequest request) {
        AuditLog log = new AuditLog();
        log.setActor(user == null ? "system" : user.getEmail());
        log.setUserId(user == null ? null : user.getId());
        log.setRoles(user == null ? null : String.join(",", user.roleNames()));
        log.setAction(action);
        log.setAggregateType(aggregateType);
        log.setAggregateId(aggregateId);
        log.setIpAddress(request == null ? null : clientIp(request));
        log.setUserAgent(request == null ? null : request.getHeader("User-Agent"));
        log.setOldValuesJson(toJson(oldValues));
        log.setNewValuesJson(toJson(newValues));
        auditLogRepository.save(log);

        auditEventRepository.save(AuditEvent.builder()
                .actor(log.getActor())
                .userId(log.getUserId())
                .roles(log.getRoles())
                .action(action)
                .aggregateType(aggregateType)
                .aggregateId(aggregateId)
                .ipAddress(log.getIpAddress())
                .userAgent(log.getUserAgent())
                .oldValues(oldValues)
                .newValues(newValues)
                .occurredAt(Instant.now())
                .build());
    }

    public List<AuditLog> search(String actor, String aggregateType, Instant from, Instant to) {
        return auditLogRepository.search(blankToNull(actor), blankToNull(aggregateType), from, to);
    }

    private String toJson(Map<String, Object> values) {
        try {
            return values == null ? null : objectMapper.writeValueAsString(values);
        } catch (JsonProcessingException ex) {
            return "{\"error\":\"unserializable\"}";
        }
    }

    private String clientIp(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-Forwarded-For");
        return forwardedFor == null || forwardedFor.isBlank() ? request.getRemoteAddr() : forwardedFor.split(",")[0].trim();
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
