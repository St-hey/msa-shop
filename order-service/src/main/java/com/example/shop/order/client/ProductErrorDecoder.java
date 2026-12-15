package com.example.shop.order.client;

import com.example.shop.common.NotFoundException;
import com.example.shop.common.OutOfStockException;
import com.example.shop.common.ProductServiceException;
import feign.Response;
import feign.codec.ErrorDecoder;

public class ProductErrorDecoder implements ErrorDecoder {

    @Override
    public Exception decode(String methodKey, Response response) {
        return switch (response.status()) {
            case 404 -> new NotFoundException("상품이 없습니다");
            case 409 -> new OutOfStockException("재고가 부족합니다");
            default -> new ProductServiceException("상품 서비스 오류: " + response.status());
        };
    }
}
