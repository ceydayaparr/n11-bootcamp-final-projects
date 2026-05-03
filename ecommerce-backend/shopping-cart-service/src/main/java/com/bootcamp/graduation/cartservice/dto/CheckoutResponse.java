package com.bootcamp.graduation.cartservice.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
public class CheckoutResponse {
    private Long orderId;
    private String orderStatus;
    private BigDecimal totalAmount;
    private String message;
}
