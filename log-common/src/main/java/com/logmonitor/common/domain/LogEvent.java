package com.logmonitor.common.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.util.UUID;

/**
 * Immutable value object representing a structured log event.
 * Shared between producer and consumer modules.
 */
public record LogEvent(
        String eventId,
        String serviceName,
        LogLevel level,
        String message,
        String timestamp
) {

    public static LogEvent create(String serviceName, LogLevel level, String message) {
        return new LogEvent(
                UUID.randomUUID().toString(),
                serviceName,
                level,
                message,
                Instant.now().toString()
        );
    }

    @JsonCreator
    public LogEvent(
            @JsonProperty("eventId") String eventId,
            @JsonProperty("serviceName") String serviceName,
            @JsonProperty("level") LogLevel level,
            @JsonProperty("message") String message,
            @JsonProperty("timestamp") String timestamp
    ) {
        this.eventId = eventId;
        this.serviceName = serviceName;
        this.level = level;
        this.message = message;
        this.timestamp = timestamp;
    }

    public boolean isCritical() {
        return level == LogLevel.ERROR || level == LogLevel.CRITICAL;
    }
}

