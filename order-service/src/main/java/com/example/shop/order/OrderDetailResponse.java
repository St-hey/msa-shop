package com.example.shop.order;

import com.example.shop.order.client.PaymentStatus;
import java.time.LocalDateTime;

public record OrderDetailResponse(
        String orderId,
        Long memberId,
        Long productId,
        int price,
        int quantity,
        int totalPrice,
        OrderStatus status,
        String cancelReason,
        String address,
        String paymentStatus,
        LocalDateTime createdAt) {

    public static OrderDetailResponse of(Order order, PaymentStatus paymentStatus) {
        return new OrderDetailResponse(
                order.getOrderId(),
                order.getMemberId(),
                order.getProductId(),
                order.getPrice(),
                order.getQuantity(),
                order.getTotalPrice(),
                order.getStatus(),
                order.getCancelReason(),
                order.getAddress(),
                paymentStatus.status(),
                order.getCreatedAt());
    }
}
