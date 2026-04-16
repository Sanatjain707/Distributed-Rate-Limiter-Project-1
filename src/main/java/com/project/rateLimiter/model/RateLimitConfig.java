package com.project.rateLimiter.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RateLimitConfig {
    private int capacity;
    private int refillRate;
}