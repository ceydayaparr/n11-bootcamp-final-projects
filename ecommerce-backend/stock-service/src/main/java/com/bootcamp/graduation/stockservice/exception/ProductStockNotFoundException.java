package com.bootcamp.graduation.stockservice.exception;

public class ProductStockNotFoundException extends RuntimeException {
    public ProductStockNotFoundException(Long productId) {
        super("Product stock not found for productId: " + productId);
    }
}
