package com.example.shop.product.event;

import java.time.LocalDateTime;
import java.util.UUID;

public record StockRejectedEvent(
        String eventId, LocalDateTime occurredAt, String orderId, Long productId, int quantity) {

    public static StockRejectedEvent of(OrderCreatedEvent event) {
        return new StockRejectedEvent(
                UUID.randomUUID().toString(), LocalDateTime.now(),
                event.orderId(), event.productId(), event.quantity());
    }
}
