package com.example.shop.order.event;

import com.example.shop.order.Order;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrderEventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void orderCreated(Order order) {
        kafkaTemplate.send("order-created", order.getOrderId(), OrderCreatedEvent.from(order));
    }

    public void orderCancelled(Order order) {
        kafkaTemplate.send("order-cancelled", order.getOrderId(), OrderCancelledEvent.of(order));
    }
}
