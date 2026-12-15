package com.example.shop.payment.event;

import com.example.shop.payment.Payment;
import java.time.LocalDateTime;
import java.util.UUID;

public record PaymentFailedEvent(
        String eventId, LocalDateTime occurredAt, String orderId, int amount, String reason) {

    public static PaymentFailedEvent of(Payment payment, String reason) {
        return new PaymentFailedEvent(
                UUID.randomUUID().toString(), LocalDateTime.now(), payment.getOrderId(), payment.getAmount(), reason);
    }
}
