package com.example.shop.order;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record OrderRequest(
        @NotNull Long productId,
        @Min(1) int quantity,
        @Size(max = 200) String address) {
}
