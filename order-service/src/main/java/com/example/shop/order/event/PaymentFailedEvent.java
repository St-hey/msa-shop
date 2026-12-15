package com.example.shop.order.event;

public record PaymentFailedEvent(String eventId, String orderId, String reason) {
}
