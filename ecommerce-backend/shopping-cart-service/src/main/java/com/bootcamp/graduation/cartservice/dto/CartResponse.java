package com.bootcamp.graduation.cartservice.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
public class CartResponse {
    private Long id;
    private String username;
    private List<CartItemResponse> items;
    private BigDecimal grandTotal;
    private Integer totalItemCount;
    private LocalDateTime updatedAt;
}
