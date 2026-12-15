package com.example.shop.order;

import java.time.LocalDateTime;

public record OrderResponse(
        String orderId,
        Long memberId,
        Long productId,
        int price,
        int quantity,
        int totalPrice,
        OrderStatus status,
        String cancelReason,
        String address,
        LocalDateTime createdAt) {

    public static OrderResponse from(Order order) {
        return new OrderResponse(
                order.getOrderId(),
                order.getMemberId(),
                order.getProductId(),
                order.getPrice(),
                order.getQuantity(),
                order.getTotalPrice(),
                order.getStatus(),
                order.getCancelReason(),
                order.getAddress(),
                order.getCreatedAt());
    }
}
