package com.example.shop.common;

import io.micrometer.context.ContextExecutorService;
import io.micrometer.context.ContextSnapshotFactory;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.springframework.cloud.circuitbreaker.resilience4j.Resilience4JCircuitBreakerFactory;
import org.springframework.cloud.client.circuitbreaker.Customizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CircuitBreakerTracingConfig {

    @Bean
    public Customizer<Resilience4JCircuitBreakerFactory> tracingExecutorCustomizer() {
        ExecutorService executor = ContextExecutorService.wrap(
                Executors.newCachedThreadPool(),
                ContextSnapshotFactory.builder().build());
        return factory -> factory.configureExecutorService(executor);
    }
}
