package com.example.shop.order;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "orders")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Order {

    @Id
    @Column(name = "order_id", length = 36)
    private String orderId;

    @Column(name = "member_id", nullable = false)
    private Long memberId;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(nullable = false)
    private int price;

    @Column(nullable = false)
    private int quantity;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private OrderStatus status;

    @Column(name = "cancel_reason", length = 50)
    private String cancelReason;

    @Column(length = 200)
    private String address;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public static Order of(Long memberId, Long productId, int price, int quantity) {
        return of(memberId, productId, price, quantity, null);
    }

    public static Order of(Long memberId, Long productId, int price, int quantity, String address) {
        Order order = new Order();
        order.orderId = UUID.randomUUID().toString();
        order.memberId = memberId;
        order.productId = productId;
        order.price = price;
        order.quantity = quantity;
        order.address = address;
        order.status = OrderStatus.PENDING;
        order.createdAt = LocalDateTime.now();
        return order;
    }

    public boolean markPaid() {
        if (status != OrderStatus.PENDING) {
            return false;
        }
        status = OrderStatus.PAID;
        return true;
    }

    public boolean cancel(String reason) {
        if (status == OrderStatus.CANCELLED) {
            return false;
        }
        status = OrderStatus.CANCELLED;
        cancelReason = reason;
        return true;
    }

    public int getTotalPrice() {
        return price * quantity;
    }
}
