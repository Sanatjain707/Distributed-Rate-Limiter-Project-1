package com.project.rateLimiter.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    @GetMapping("/api/hello")
    public String hello() {
        return "Hello, rate limiter working!";
    }

    @GetMapping("/api/premium")
    public String premium() {
        return "Premium API!";
    }
}
