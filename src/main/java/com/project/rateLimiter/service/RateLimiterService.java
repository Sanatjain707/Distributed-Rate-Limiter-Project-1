package com.project.rateLimiter.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
@Slf4j
public class RateLimiterService {

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private DefaultRedisScript<Long> script;

    @Autowired
    private MeterRegistry meterRegistry;

    private Counter allowedCounter;
    private Counter blockedCounter;

    @PostConstruct
    public void init() {
        allowedCounter = meterRegistry.counter("rate_limiter_allowed");
        blockedCounter = meterRegistry.counter("rate_limiter_blocked");
        log.info("✅ RateLimiterService initialized");
    }

    @CircuitBreaker(name = "redisBreaker", fallbackMethod = "fallback")
    public boolean allowRequest(String userId, String apiPath) {

        log.info("SlidingWindow HIT user={} api={}", userId, apiPath);

        String key = "rate_limit:" + userId + ":" + apiPath;
        List<String> keys = Collections.singletonList(key);

        int maxRequests = 10;
        long windowMs = 60000;

        String[] args = new String[]{
                String.valueOf(maxRequests),
                String.valueOf(windowMs),
                String.valueOf(System.currentTimeMillis())
        };

        try {
            Long result = redisTemplate.execute(script, keys, args);

            log.info("Sliding window result = {}", result);

            boolean isAllowed = result != null && result == 1L;

            if (isAllowed) {
                allowedCounter.increment();
            } else {
                blockedCounter.increment();
                log.warn("Rate limit exceeded for user={} api={}", userId, apiPath);
            }

            return isAllowed;

        } catch (Exception e) {
            log.error("Redis failure, allowing request (fail-open)", e);
            allowedCounter.increment();
            return true;
        }
    }

    public boolean fallback(String userId, String apiPath, Exception e) {
        log.error("Circuit breaker fallback triggered for user={} api={}", userId, apiPath, e);
        allowedCounter.increment();
        return true;
    }
}