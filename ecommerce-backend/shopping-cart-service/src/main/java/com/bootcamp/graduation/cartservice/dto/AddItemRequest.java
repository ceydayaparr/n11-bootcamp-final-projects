package com.bootcamp.graduation.cartservice.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
public class AddItemRequest {

    @NotBlank
    private String username;

    @NotNull
    private Long productId;

    @NotBlank
    private String productName;

    @NotNull
    @DecimalMin("0.01")
    private BigDecimal unitPrice;

    @NotNull
    @Min(1)
    private Integer quantity;
}
