package com.example.shop.notification.event;

public record OrderCancelledEvent(String eventId, String orderId, String reason) {
}
