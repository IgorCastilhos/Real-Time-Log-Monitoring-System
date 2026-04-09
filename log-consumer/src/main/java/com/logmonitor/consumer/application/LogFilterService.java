package com.logmonitor.consumer.application;

import com.logmonitor.common.domain.LogEvent;
import org.springframework.stereotype.Service;

/**
 * Application service — filters incoming log events and persists only critical ones.
 * No framework dependencies; pure orchestration logic.
 */
@Service
public class LogFilterService {

    private final CriticalLogRepository criticalLogRepository;

    public LogFilterService(CriticalLogRepository criticalLogRepository) {
        this.criticalLogRepository = criticalLogRepository;
    }

    public void process(LogEvent event) {
        if (!event.isCritical()) {
            return;
        }
        criticalLogRepository.save(event);
    }
}

