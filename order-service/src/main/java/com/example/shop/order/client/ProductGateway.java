package com.example.shop.order.client;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProductGateway {

    private final ProductClient productClient;

    @Retry(name = "product")
    @CircuitBreaker(name = "product")
    public ProductResponse getProduct(Long id) {
        log.info("상품 조회 호출 productId={}", id);
        return productClient.getProduct(id);
    }
}
