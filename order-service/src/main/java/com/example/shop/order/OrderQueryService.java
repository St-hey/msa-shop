package com.example.shop.order;

import com.example.shop.common.NotFoundException;
import com.example.shop.order.client.PaymentClient;
import com.example.shop.order.client.PaymentStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderQueryService {

    private final OrderRepository orderRepository;
    private final PaymentClient paymentClient;
    private final CircuitBreakerFactory circuitBreakerFactory;

    public OrderDetailResponse getOrder(String orderId) {
        Order order = orderRepository.findByOrderId(orderId)
                .orElseThrow(() -> new NotFoundException("주문이 없습니다"));

        PaymentStatus status = circuitBreakerFactory.create("payment").run(
                () -> paymentClient.getStatus(orderId),
                throwable -> {
                    log.warn("결제 상태 조회 실패, 대체 응답 사용 orderId={} 이유={}", orderId, throwable.toString());
                    return PaymentStatus.UNKNOWN;
                });

        return OrderDetailResponse.of(order, status);
    }
}
