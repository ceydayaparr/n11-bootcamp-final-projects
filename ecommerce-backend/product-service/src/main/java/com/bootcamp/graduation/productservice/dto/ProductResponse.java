package com.bootcamp.graduation.productservice.dto;

import com.bootcamp.graduation.productservice.entity.Category;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class ProductResponse {

    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private String brand;
    private String imageUrl;
    private Category category;
    private LocalDateTime createdAt;
}
