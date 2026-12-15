package com.example.shop.store;

public record StoreResponse(Long id, String name, Long sellerId) {

    public static StoreResponse from(Store store) {
        return new StoreResponse(store.getId(), store.getName(), store.getSellerId());
    }
}
