package com.example.shop.payment;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private static final int LIMIT = 1_000_000;

    private final PaymentRepository paymentRepository;

    @Transactional
    public Payment pay(String orderId, int amount) {
        PaymentStatus status = amount > LIMIT ? PaymentStatus.FAILED : PaymentStatus.COMPLETED;
        Payment payment = paymentRepository.save(Payment.of(orderId, amount, status));
        log.info("결제 orderId={} amount={} 결과={}", orderId, amount, status);
        return payment;
    }

    @Transactional(readOnly = true)
    public boolean exists(String orderId) {
        return paymentRepository.findByOrderId(orderId).isPresent();
    }

    @Transactional
    public void cancel(String orderId) {
        Payment payment = paymentRepository.findByOrderId(orderId).orElse(null);
        if (payment == null) {
            paymentRepository.save(Payment.cancelled(orderId));
            log.info("결제 전에 취소된 주문이다. 결제하지 않게 표시한다 orderId={}", orderId);
            return;
        }
        if (payment.refund()) {
            log.info("환불 orderId={} amount={}", orderId, payment.getAmount());
        }
    }

    @Transactional(readOnly = true)
    public PaymentStatusResponse getStatus(String orderId) {
        return paymentRepository.findByOrderId(orderId)
                .map(payment -> new PaymentStatusResponse(orderId, payment.getStatus().name()))
                .orElseGet(() -> new PaymentStatusResponse(orderId, "PENDING"));
    }
}
