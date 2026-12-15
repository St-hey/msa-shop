package com.example.shop.payment.event;

import com.example.shop.payment.Payment;
import java.time.LocalDateTime;
import java.util.UUID;

public record PaymentCompletedEvent(String eventId, LocalDateTime occurredAt, String orderId, int amount) {

    public static PaymentCompletedEvent of(Payment payment) {
        return new PaymentCompletedEvent(
                UUID.randomUUID().toString(), LocalDateTime.now(), payment.getOrderId(), payment.getAmount());
    }
}
