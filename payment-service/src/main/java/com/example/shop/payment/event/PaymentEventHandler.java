package com.example.shop.payment.event;

import com.example.shop.payment.Payment;
import com.example.shop.payment.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentEventHandler {

    private final PaymentService paymentService;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @KafkaListener(topics = "order-created", properties =
            "spring.json.value.default.type=com.example.shop.payment.event.OrderCreatedEvent")
    public void onOrderCreated(OrderCreatedEvent event) {
        log.info("주문 생성 이벤트를 받았다 orderId={} totalPrice={}", event.orderId(), event.totalPrice());
        if (paymentService.exists(event.orderId())) {
            log.info("이미 결제했거나 취소된 주문이라 건너뛴다 orderId={}", event.orderId());
            return;
        }
        Payment payment = paymentService.pay(event.orderId(), event.totalPrice());

        if (payment.isCompleted()) {
            kafkaTemplate.send("payment-completed", event.orderId(), PaymentCompletedEvent.of(payment));
        } else {
            kafkaTemplate.send("payment-failed", event.orderId(), PaymentFailedEvent.of(payment, "LIMIT_EXCEEDED"));
        }
    }

    @KafkaListener(topics = "order-cancelled", properties =
            "spring.json.value.default.type=com.example.shop.payment.event.OrderCancelledEvent")
    public void onOrderCancelled(OrderCancelledEvent event) {
        log.info("주문 취소 이벤트를 받았다 orderId={} 이유={}", event.orderId(), event.reason());
        paymentService.cancel(event.orderId());
    }
}
