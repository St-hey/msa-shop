package com.example.shop.product;

import com.example.shop.common.BusinessException;
import com.example.shop.store.Store;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "products")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "unit_price", nullable = false)
    private int price;

    @Column(nullable = false)
    private int stock;

    private String origin;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id")
    private Store store;

    public static Product of(String name, int price, int stock, String origin) {
        return of(name, price, stock, origin, null);
    }

    public static Product of(String name, int price, int stock, String origin, Store store) {
        Product product = new Product();
        product.name = name;
        product.price = price;
        product.stock = stock;
        product.origin = origin;
        product.store = store;
        return product;
    }

    public void increaseStock(int quantity) {
        stock += quantity;
    }

    public void decreaseStock(int quantity) {
        if (stock < quantity) {
            throw new BusinessException("재고가 부족합니다");
        }
        stock -= quantity;
    }
}
