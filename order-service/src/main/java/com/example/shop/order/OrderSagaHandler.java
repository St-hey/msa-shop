package com.example.shop.order;

import com.example.shop.order.event.OrderEventPublisher;
import com.example.shop.order.event.PaymentCompletedEvent;
import com.example.shop.order.event.PaymentFailedEvent;
import com.example.shop.order.event.StockRejectedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderSagaHandler {

    private final OrderRepository orderRepository;
    private final OrderEventPublisher orderEventPublisher;
    private final OrderMetrics orderMetrics;

    @KafkaListener(topics = "payment-completed", properties =
            "spring.json.value.default.type=com.example.shop.order.event.PaymentCompletedEvent")
    @Transactional
    public void onPaymentCompleted(PaymentCompletedEvent event) {
        Order order = orderRepository.findByOrderId(event.orderId()).orElseThrow();
        if (order.markPaid()) {
            log.info("주문 상태 PENDING → PAID orderId={}", order.getOrderId());
        }
    }

    @KafkaListener(topics = "payment-failed", properties =
            "spring.json.value.default.type=com.example.shop.order.event.PaymentFailedEvent")
    @Transactional
    public void onPaymentFailed(PaymentFailedEvent event) {
        Order order = orderRepository.findByOrderId(event.orderId()).orElseThrow();
        if (!order.cancel("PAYMENT_FAILED")) {
            return;
        }
        log.info("주문 취소 orderId={} 이유={}", order.getOrderId(), order.getCancelReason());
        orderEventPublisher.orderCancelled(order);
        orderMetrics.orderCancelled();
    }

    @KafkaListener(topics = "stock-rejected", properties =
            "spring.json.value.default.type=com.example.shop.order.event.StockRejectedEvent")
    @Transactional
    public void onStockRejected(StockRejectedEvent event) {
        Order order = orderRepository.findByOrderId(event.orderId()).orElseThrow();
        if (!order.cancel("STOCK_REJECTED")) {
            return;
        }
        log.info("주문 취소 orderId={} 이유={}", order.getOrderId(), order.getCancelReason());
        orderEventPublisher.orderCancelled(order);
        orderMetrics.orderCancelled();
    }
}
