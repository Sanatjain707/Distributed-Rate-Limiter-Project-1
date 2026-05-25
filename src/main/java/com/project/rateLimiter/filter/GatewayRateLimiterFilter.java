package com.project.rateLimiter.filter;

import com.project.rateLimiter.service.RateLimiterService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Slf4j
@Component
@RequiredArgsConstructor
public class GatewayRateLimiterFilter implements GlobalFilter, Ordered {

    private final RateLimiterService service;

    @PostConstruct
    public void init() {
        log.info("✅ GatewayRateLimiterFilter registered");
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        String userIdHeader = exchange.getRequest().getHeaders().getFirst("X-User-Id");
        final String userId = (userIdHeader != null && !userIdHeader.isBlank()) ? userIdHeader : "anonymous";
        String path = exchange.getRequest().getPath().toString();

        log.info("🔍 Filter hit - user={} path={}", userId, path);

        return Mono.fromCallable(() -> service.allowRequest(userId, path))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(isAllowed -> {
                    if (!isAllowed) {
                        log.warn("🚫 Rate limit exceeded - user={} path={}", userId, path);
                        exchange.getResponse().setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
                        return exchange.getResponse().setComplete();
                    }
                    log.info("✅ Request allowed - user={} path={}", userId, path);
                    return chain.filter(exchange);
                });
    }
}