package com.logmonitor.producer.infrastructure.kafka;

import com.logmonitor.common.domain.LogEvent;
import com.logmonitor.producer.application.LogEventPublisher;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Driven adapter — publishes LogEvents to the Kafka "logs" topic,
 * keyed by serviceName so all logs from the same service land on the same partition.
 */
@Component
public class KafkaLogEventPublisher implements LogEventPublisher {

    private static final String TOPIC = "logs";

    private final KafkaTemplate<String, LogEvent> kafkaTemplate;

    public KafkaLogEventPublisher(KafkaTemplate<String, LogEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public void publish(LogEvent event) {
        kafkaTemplate.send(TOPIC, event.serviceName(), event);
    }
}

