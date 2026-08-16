package com.campusos.admin.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class MaintenanceJobs {

    @Scheduled(cron = "${campusos.jobs.daily-maintenance-cron:0 15 2 * * *}")
    public void dailyMaintenance() {
        log.info("daily maintenance job completed: refresh-token cleanup delegated to Redis TTL; archival hooks ready");
    }
}
