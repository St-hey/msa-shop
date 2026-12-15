package com.example.shop.notification;

import com.example.shop.common.ChaosProperties;
import com.example.shop.notification.event.OrderCancelledEvent;
import com.example.shop.notification.event.OrderCreatedEvent;
import com.example.shop.notification.event.PaymentCompletedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationEventHandler {

    private final ChaosProperties chaosProperties;

    @KafkaListener(topics = "order-created", properties =
            "spring.json.value.default.type=com.example.shop.notification.event.OrderCreatedEvent")
    public void onOrderCreated(OrderCreatedEvent event) throws InterruptedException {
        delay();
        log.info("[알림] 주문 접수 orderId={} 회원={} 금액={}", event.orderId(), event.memberId(), event.totalPrice());
    }

    @KafkaListener(topics = "payment-completed", properties =
            "spring.json.value.default.type=com.example.shop.notification.event.PaymentCompletedEvent")
    public void onPaymentCompleted(PaymentCompletedEvent event) throws InterruptedException {
        delay();
        log.info("[알림] 결제 완료 orderId={} 금액={}", event.orderId(), event.amount());
    }

    @KafkaListener(topics = "order-cancelled", properties =
            "spring.json.value.default.type=com.example.shop.notification.event.OrderCancelledEvent")
    public void onOrderCancelled(OrderCancelledEvent event) throws InterruptedException {
        delay();
        log.info("[알림] 주문 취소 orderId={} 이유={}", event.orderId(), event.reason());
    }

    private void delay() throws InterruptedException {
        long delayMs = chaosProperties.getDelayMs();
        if (delayMs > 0) {
            Thread.sleep(delayMs);
        }
    }
}
