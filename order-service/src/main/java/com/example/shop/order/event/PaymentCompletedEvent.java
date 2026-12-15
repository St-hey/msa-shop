package com.example.shop.order.event;

public record PaymentCompletedEvent(String eventId, String orderId) {
}
