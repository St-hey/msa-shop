package com.example.shop.order.event;

public record StockRejectedEvent(String eventId, String orderId) {
}
