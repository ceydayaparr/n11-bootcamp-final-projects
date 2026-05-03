package com.bootcamp.graduation.cartservice.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UpdateItemRequest {

    @NotNull
    @Min(1)
    private Integer quantity;
}
