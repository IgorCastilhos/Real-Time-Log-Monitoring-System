package com.logmonitor.consumer.application;

import com.logmonitor.common.domain.LogEvent;

import java.util.List;
import java.util.Map;

/**
 * Port interface — abstracts persistence of critical log entries.
 * Redis adapter implements this.
 */
public interface CriticalLogRepository {

    void save(LogEvent event);

    List<LogEvent> findLatest(int count);

    Map<String, Long> countByService();
}

