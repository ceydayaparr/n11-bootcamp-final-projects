package com.bootcamp.graduation.cartservice.exception;

public class CartItemNotFoundException extends RuntimeException {
    public CartItemNotFoundException(Long productId) {
        super("CartItem not found: productId=" + productId);
    }
}
