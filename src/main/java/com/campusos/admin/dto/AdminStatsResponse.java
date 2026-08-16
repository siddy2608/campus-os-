package com.campusos.admin.dto;

public record AdminStatsResponse(
        long users,
        long applications,
        long applicants,
        long auditLogs,
        long notifications
) {
}
