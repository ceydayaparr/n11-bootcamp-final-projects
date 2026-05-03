package com.bootcamp.graduation.stockservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductStockResponse {
    private Long productId;
    private String productName;
    private Integer availableQuantity;
    private Integer reservedQuantity;
}
