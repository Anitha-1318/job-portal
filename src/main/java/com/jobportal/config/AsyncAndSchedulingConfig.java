package com.jobportal.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Enables asynchronous email notifications and scheduled background tasks.
 */
@Configuration
@EnableAsync
@EnableScheduling
public class AsyncAndSchedulingConfig {
}
