package com.example.shop.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "payment-service")
public interface PaymentClient {

    @GetMapping("/payments/{orderId}/status")
    PaymentStatus getStatus(@PathVariable("orderId") String orderId);
}
