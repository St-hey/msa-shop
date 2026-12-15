package com.example.shop.store;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "stores")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Store {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "seller_id", nullable = false)
    private Long sellerId;

    public static Store of(String name, Long sellerId) {
        Store store = new Store();
        store.name = name;
        store.sellerId = sellerId;
        return store;
    }

    public boolean isOwnedBy(Long memberId) {
        return sellerId.equals(memberId);
    }
}
