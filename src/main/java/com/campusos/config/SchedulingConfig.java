package com.campusos.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Enables Spring's @Scheduled task infrastructure for the outbox relay and maintenance jobs. */
@Configuration
@EnableScheduling
public class SchedulingConfig {
}
