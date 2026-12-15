package com.example.shop.order;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

@Component
public class OrderMetrics {

    private final Counter created;
    private final Counter cancelled;

    public OrderMetrics(MeterRegistry registry) {
        this.created = Counter.builder("shop.orders.created")
                .description("생성된 주문 수")
                .register(registry);
        this.cancelled = Counter.builder("shop.orders.cancelled")
                .description("취소된 주문 수")
                .register(registry);
    }

    public void orderCreated() {
        created.increment();
    }

    public void orderCancelled() {
        cancelled.increment();
    }
}
