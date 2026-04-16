package com.project.rateLimiter.service;

import com.project.rateLimiter.model.RateLimitConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Service
@Slf4j
public class RateLimiterService {

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private DefaultRedisScript<Long> script;

    public boolean allowRequest(String userId, String apiPath) {

        RateLimitConfig config = getConfig(userId, apiPath);

        String key = "rate_limit:" + userId + ":" + apiPath;

        List<String> keys = Collections.singletonList(key);

        List<String> args = Arrays.asList(
                String.valueOf(config.getCapacity()),
                String.valueOf(config.getRefillRate()),
                String.valueOf(Instant.now().getEpochSecond()),
                "1"
        );

        try {
            Long result = redisTemplate.execute(script, keys, args.toArray());

            boolean allowed = result != null && result == 1;

            if (!allowed) {
                log.warn("Rate limit exceeded for user={} api={}", userId, apiPath);
            }

            return allowed;

        } catch (Exception e) {
            log.error("Redis failure, allowing request (fail-open)", e);
            return true; // fail-open strategy
        }
    }

    private RateLimitConfig getConfig(String userId, String apiPath) {

        // Production: fetch from DB or config server

        if (apiPath.contains("/premium")) {
            return new RateLimitConfig(20, 5);
        }

        return new RateLimitConfig(10, 2);
    }
}
