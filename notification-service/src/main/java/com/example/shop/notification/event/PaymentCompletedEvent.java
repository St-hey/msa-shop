package com.example.shop.notification.event;

public record PaymentCompletedEvent(String eventId, String orderId, int amount) {
}
