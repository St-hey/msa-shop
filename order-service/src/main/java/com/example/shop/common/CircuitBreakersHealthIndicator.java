package com.example.shop.common;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CircuitBreakersHealthIndicator implements HealthIndicator {

    private final CircuitBreakerRegistry circuitBreakerRegistry;

    @Override
    public Health health() {
        Health.Builder builder = Health.up();
        for (CircuitBreaker cb : circuitBreakerRegistry.getAllCircuitBreakers()) {
            CircuitBreaker.Metrics metrics = cb.getMetrics();
            Map<String, Object> detail = new LinkedHashMap<>();
            detail.put("state", cb.getState().name());
            detail.put("failureRate", metrics.getFailureRate() + "%");
            detail.put("slowCallRate", metrics.getSlowCallRate() + "%");
            detail.put("bufferedCalls", metrics.getNumberOfBufferedCalls());
            detail.put("failedCalls", metrics.getNumberOfFailedCalls());
            detail.put("notPermittedCalls", metrics.getNumberOfNotPermittedCalls());
            builder.withDetail(cb.getName(), detail);
        }
        return builder.build();
    }
}
