package com.example.shop.common;

public class OutOfStockException extends BusinessException {

    public OutOfStockException(String message) {
        super(message);
    }
}
