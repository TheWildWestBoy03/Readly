package com.example.notifications_service.config;

import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MetricsConfig {
    public MetricsConfig(MeterRegistry registry) {
        Gauge.builder("notification_info", () -> 1)
                .description("Metadata about the notification service instance")
                .tag("hostname", System.getenv("HOSTNAME"))
                .tag("service", "notifications-service")
                .register(registry);
    }
}