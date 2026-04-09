package com.logmonitor.producer.application;

import com.logmonitor.common.domain.LogEvent;

/**
 * Port interface — application layer depends on this abstraction.
 * The Kafka adapter implements it.
 */
public interface LogEventPublisher {

    void publish(LogEvent event);
}

