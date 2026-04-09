package com.logmonitor.consumer.infrastructure.redis;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.logmonitor.common.domain.LogEvent;
import com.logmonitor.consumer.application.CriticalLogRepository;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Driven adapter — stores critical logs in Redis using two structures:
 * 1. A list (LPUSH/LTRIM) for the latest N critical log events.
 * 2. A sorted set (ZINCRBY) for per-service error counts.
 */
@Repository
public class RedisCriticalLogRepository implements CriticalLogRepository {

    private static final String CRITICAL_LOGS_KEY = "critical-logs";
    private static final String ERROR_COUNTS_KEY = "error-counts-by-service";
    private static final int MAX_STORED_LOGS = 200;

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public RedisCriticalLogRepository(StringRedisTemplate redisTemplate, ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public void save(LogEvent event) {
        String json = serialize(event);

        redisTemplate.opsForList().leftPush(CRITICAL_LOGS_KEY, json);
        redisTemplate.opsForList().trim(CRITICAL_LOGS_KEY, 0, MAX_STORED_LOGS - 1);

        redisTemplate.opsForZSet().incrementScore(ERROR_COUNTS_KEY, event.serviceName(), 1);
    }

    @Override
    public List<LogEvent> findLatest(int count) {
        List<String> entries = redisTemplate.opsForList().range(CRITICAL_LOGS_KEY, 0, count - 1);
        if (entries == null) {
            return Collections.emptyList();
        }
        return entries.stream()
                .map(this::deserialize)
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, Long> countByService() {
        Set<org.springframework.data.redis.core.ZSetOperations.TypedTuple<String>> tuples =
                redisTemplate.opsForZSet().reverseRangeWithScores(ERROR_COUNTS_KEY, 0, -1);

        if (tuples == null) {
            return Collections.emptyMap();
        }

        Map<String, Long> counts = new LinkedHashMap<>();
        for (var tuple : tuples) {
            counts.put(tuple.getValue(), tuple.getScore() != null ? tuple.getScore().longValue() : 0L);
        }
        return counts;
    }

    private String serialize(LogEvent event) {
        try {
            return objectMapper.writeValueAsString(event);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize LogEvent", e);
        }
    }

    private LogEvent deserialize(String json) {
        try {
            return objectMapper.readValue(json, LogEvent.class);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to deserialize LogEvent from Redis", e);
        }
    }
}

