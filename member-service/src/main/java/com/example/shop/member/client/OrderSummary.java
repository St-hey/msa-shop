package com.example.shop.member.client;

import java.time.LocalDateTime;

public record OrderSummary(
        String orderId,
        Long memberId,
        Long productId,
        int price,
        int quantity,
        int totalPrice,
        String status,
        String cancelReason,
        LocalDateTime createdAt) {
}
