package com.example.shop.product;

import jakarta.validation.constraints.Min;

public record StockRequest(@Min(1) int quantity) {
}
