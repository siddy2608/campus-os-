package com.campusos.admin.service;

import com.campusos.admin.dto.AdminStatsResponse;
import com.campusos.admin.mongo.repository.NotificationLogRepository;
import com.campusos.admin.mysql.repository.AuditLogRepository;
import com.campusos.auth.repository.UserRepository;
import com.campusos.modules.admissions.mysql.repository.ApplicantRepository;
import com.campusos.modules.admissions.mysql.repository.ApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminDashboardService {

    private final UserRepository userRepository;
    private final ApplicationRepository applicationRepository;
    private final ApplicantRepository applicantRepository;
    private final AuditLogRepository auditLogRepository;
    private final NotificationLogRepository notificationLogRepository;

    public AdminStatsResponse stats() {
        return new AdminStatsResponse(
                userRepository.count(),
                applicationRepository.count(),
                applicantRepository.count(),
                auditLogRepository.count(),
                notificationLogRepository.count()
        );
    }
}
