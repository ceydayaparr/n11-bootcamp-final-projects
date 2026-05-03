package com.bootcamp.graduation.productservice.dto;

import com.bootcamp.graduation.productservice.entity.Category;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductUpdateRequest {

    private String name;
    private String description;
    private BigDecimal price;
    private String brand;
    private String imageUrl;
    private Category category;
}
