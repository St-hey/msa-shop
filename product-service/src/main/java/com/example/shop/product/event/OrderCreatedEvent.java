package com.example.shop.product.event;

public record OrderCreatedEvent(String eventId, String orderId, Long productId, int quantity) {
}
