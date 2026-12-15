package com.example.shop.notification.event;

public record OrderCreatedEvent(String eventId, String orderId, Long memberId, int totalPrice) {
}
