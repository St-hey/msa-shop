package com.example.shop.product.event;

public record OrderCancelledEvent(String eventId, String orderId, Long productId, int quantity, String reason) {
}
