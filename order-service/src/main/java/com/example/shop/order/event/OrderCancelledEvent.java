package com.example.shop.order.event;

import com.example.shop.order.Order;
import java.time.LocalDateTime;
import java.util.UUID;

public record OrderCancelledEvent(
        String eventId,
        LocalDateTime occurredAt,
        String orderId,
        Long productId,
        int quantity,
        String reason) {

    public static OrderCancelledEvent of(Order order) {
        return new OrderCancelledEvent(
                UUID.randomUUID().toString(),
                LocalDateTime.now(),
                order.getOrderId(),
                order.getProductId(),
                order.getQuantity(),
                order.getCancelReason());
    }
}
