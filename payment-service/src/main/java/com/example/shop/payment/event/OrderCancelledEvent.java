package com.example.shop.payment.event;

public record OrderCancelledEvent(String eventId, String orderId, String reason) {
}
