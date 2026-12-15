package com.example.shop.product;

public record ProductResponse(Long id, String name, int price, int stock, String origin, Long storeId) {

    public static ProductResponse from(Product product) {
        return new ProductResponse(product.getId(), product.getName(), product.getPrice(), product.getStock(),
                product.getOrigin(), product.getStore() == null ? null : product.getStore().getId());
    }
}
