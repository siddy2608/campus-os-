package com.campusos.modules.admissions.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

public record ApplicationResponse(
        Long id,
        String applicationNumber,
        String applicantName,
        String applicantEmail,
        Long programId,
        String programCode,
        String programName,
        String departmentCode,
        String status,
        BigDecimal meritScore,
        Instant submittedAt,
        String entranceExam,
        Integer entranceRank,
        Map<String, String> links
) {
}
