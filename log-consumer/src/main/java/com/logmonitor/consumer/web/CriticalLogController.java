package com.logmonitor.consumer.web;

import com.logmonitor.common.domain.LogEvent;
import com.logmonitor.consumer.application.CriticalLogRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/logs")
public class CriticalLogController {

    private final CriticalLogRepository criticalLogRepository;

    public CriticalLogController(CriticalLogRepository criticalLogRepository) {
        this.criticalLogRepository = criticalLogRepository;
    }

    @GetMapping("/critical")
    public ResponseEntity<Map<String, Object>> getLatestCriticalLogs(
            @RequestParam(defaultValue = "50") int limit
    ) {
        List<LogEvent> logs = criticalLogRepository.findLatest(limit);
        return ResponseEntity.ok(Map.of("data", logs, "meta", Map.of("count", logs.size())));
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getErrorCountsByService() {
        Map<String, Long> counts = criticalLogRepository.countByService();
        return ResponseEntity.ok(Map.of("data", counts));
    }
}

