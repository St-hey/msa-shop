package com.example.shop.common;

import com.example.shop.product.Product;
import com.example.shop.product.ProductRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final ProductRepository productRepository;

    @Override
    public void run(String... args) {
        if (productRepository.count() > 0) {
            return;
        }
        productRepository.saveAll(List.of(
                Product.of("기계식 키보드", 89000, 1000000, "대한민국"),
                Product.of("무선 마우스", 35000, 500, "중국"),
                Product.of("27인치 모니터", 320000, 100, "대한민국"),
                Product.of("USB-C 허브", 42000, 300, "대만"),
                Product.of("노트북 거치대", 28000, 10, "베트남")));
    }
}
