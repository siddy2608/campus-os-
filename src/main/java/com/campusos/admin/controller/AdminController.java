package com.campusos.admin.controller;

import com.campusos.admin.mysql.entity.AuditLog;
import com.campusos.admin.dto.AdminStatsResponse;
import com.campusos.admin.service.AuditService;
import com.campusos.admin.service.AdminDashboardService;
import com.campusos.auth.dto.UserSummary;
import com.campusos.auth.repository.UserRepository;
import com.campusos.common.response.ApiResponse;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminDashboardService dashboardService;
    private final AuditService auditService;
    private final UserRepository userRepository;

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<AdminStatsResponse>> stats() {
        return ResponseEntity.ok(ApiResponse.success("Dashboard stats loaded", dashboardService.stats()));
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<UserSummary>>> users() {
        List<UserSummary> users = userRepository.findAll().stream()
                .map(user -> new UserSummary(user.getId(), user.getFullName(), user.getEmail(), user.roleNames()))
                .toList();
        return ResponseEntity.ok(ApiResponse.success("Users loaded", users));
    }

    @GetMapping("/audit-logs")
    public ResponseEntity<ApiResponse<List<AuditLog>>> auditLogs(
            @RequestParam(required = false) String actor,
            @RequestParam(required = false) String aggregateType,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to) {
        return ResponseEntity.ok(ApiResponse.success("Audit logs loaded", auditService.search(actor, aggregateType, from, to)));
    }

    @GetMapping(value = "/audit-logs.csv", produces = "text/csv")
    public ResponseEntity<String> auditLogsCsv() {
        StringBuilder csv = new StringBuilder("id,actor,action,aggregateType,aggregateId,occurredAt\n");
        auditService.search(null, null, null, null).forEach(log -> csv
                .append(log.getId()).append(',')
                .append(escape(log.getActor())).append(',')
                .append(escape(log.getAction())).append(',')
                .append(escape(log.getAggregateType())).append(',')
                .append(escape(log.getAggregateId())).append(',')
                .append(log.getOccurredAt()).append('\n'));
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=audit-logs.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv.toString());
    }

    private String escape(String value) {
        return value == null ? "" : "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
