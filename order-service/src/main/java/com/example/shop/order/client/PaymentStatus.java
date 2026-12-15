package com.example.shop.order.client;

public record PaymentStatus(String orderId, String status) {

    public static final PaymentStatus UNKNOWN = new PaymentStatus(null, "UNKNOWN");
}
