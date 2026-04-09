package com.logmonitor.consumer.infrastructure.kafka;

import com.logmonitor.common.domain.LogEvent;
import com.logmonitor.consumer.application.LogFilterService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Driving adapter — consumes LogEvents from the Kafka "logs" topic
 * and delegates to the application-layer filter service.
 */
@Component
public class KafkaLogEventConsumer {

    private final LogFilterService logFilterService;

    public KafkaLogEventConsumer(LogFilterService logFilterService) {
        this.logFilterService = logFilterService;
    }

    @KafkaListener(
            topics = "logs",
            groupId = "log-monitor-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void onLogEvent(LogEvent event) {
        logFilterService.process(event);
    }
}

