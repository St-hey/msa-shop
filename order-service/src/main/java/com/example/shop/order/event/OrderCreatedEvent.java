package com.example.shop.order.event;

import com.example.shop.order.Order;
import java.time.LocalDateTime;
import java.util.UUID;

public record OrderCreatedEvent(
        String eventId,
        LocalDateTime occurredAt,
        String orderId,
        Long memberId,
        Long productId,
        int quantity,
        int totalPrice,
        String address) {

    public static OrderCreatedEvent from(Order order) {
        return new OrderCreatedEvent(
                UUID.randomUUID().toString(),
                LocalDateTime.now(),
                order.getOrderId(),
                order.getMemberId(),
                order.getProductId(),
                order.getQuantity(),
                order.getTotalPrice(),
                order.getAddress());
    }
}
