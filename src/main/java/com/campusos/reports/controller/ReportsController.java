package com.campusos.reports.controller;

import com.campusos.common.response.ApiResponse;
import com.campusos.modules.admissions.mysql.repository.ApplicationRepository;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','FACULTY')")
public class ReportsController {

    private final ApplicationRepository applicationRepository;

    @GetMapping("/admissions")
    public ResponseEntity<?> admissions(@RequestParam(defaultValue = "json") String format) {
        long total = applicationRepository.count();
        if ("csv".equalsIgnoreCase(format)) {
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=admissions-report.csv")
                    .contentType(MediaType.parseMediaType("text/csv"))
                    .body("metric,value\napplications," + total + "\n");
        }
        return ResponseEntity.ok(ApiResponse.success("Admissions report loaded", Map.of("applications", total)));
    }
}
