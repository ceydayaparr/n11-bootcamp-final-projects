package com.bootcamp.graduation.stockservice.exception;

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(Long productId, int requested, int available) {
        super(String.format("Insufficient stock for productId=%d. Requested: %d, Available: %d",
                productId, requested, available));
    }
}
