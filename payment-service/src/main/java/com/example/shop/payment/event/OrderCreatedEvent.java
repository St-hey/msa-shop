package com.example.shop.payment.event;

public record OrderCreatedEvent(String eventId, String orderId, int totalPrice) {
}
