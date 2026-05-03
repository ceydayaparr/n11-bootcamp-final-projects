package com.bootcamp.graduation.stockservice.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductStockRequest {

    @NotNull
    private Long productId;

    @NotBlank
    private String productName;

    @NotNull
    @Min(0)
    private Integer availableQuantity;
}
