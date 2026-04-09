package com.logmonitor.producer.simulation;

import com.logmonitor.common.domain.LogEvent;
import com.logmonitor.common.domain.LogLevel;
import com.logmonitor.producer.application.LogEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Random;

/**
 * Driving adapter — simulates log generation from multiple services.
 * Runs on a fixed schedule, producing random log events at varying severity.
 */
@Component
public class LogSimulationRunner {

    private static final List<String> SERVICE_NAMES = List.of(
            "auth-service",
            "payment-service",
            "order-service",
            "notification-service",
            "inventory-service"
    );

    private static final List<String> ERROR_MESSAGES = List.of(
            "Connection refused to downstream dependency",
            "Timeout waiting for response from database",
            "NullPointerException in request handler",
            "Out of memory: heap space exhausted",
            "Circuit breaker tripped for external API"
    );

    private static final List<String> INFO_MESSAGES = List.of(
            "Request processed successfully",
            "User authenticated",
            "Cache refreshed",
            "Health check passed",
            "Scheduled job completed"
    );

    private final LogEventPublisher publisher;
    private final Random random = new Random();

    public LogSimulationRunner(LogEventPublisher publisher) {
        this.publisher = publisher;
    }

    @Scheduled(fixedRateString = "${simulation.rate-ms:1000}")
    public void generateLogEvent() {
        String serviceName = pickRandom(SERVICE_NAMES);
        LogLevel level = pickWeightedLevel();
        String message = level.ordinal() >= LogLevel.ERROR.ordinal()
                ? pickRandom(ERROR_MESSAGES)
                : pickRandom(INFO_MESSAGES);

        LogEvent event = LogEvent.create(serviceName, level, message);
        publisher.publish(event);
    }

    /**
     * Weighted distribution: ~60% INFO/DEBUG, ~25% WARN, ~15% ERROR/CRITICAL.
     * Ensures a realistic mix while still producing enough errors to observe.
     */
    private LogLevel pickWeightedLevel() {
        int roll = random.nextInt(100);
        if (roll < 30) return LogLevel.DEBUG;
        if (roll < 60) return LogLevel.INFO;
        if (roll < 85) return LogLevel.WARN;
        if (roll < 95) return LogLevel.ERROR;
        return LogLevel.CRITICAL;
    }

    private <T> T pickRandom(List<T> items) {
        return items.get(random.nextInt(items.size()));
    }
}

