package com.bootcamp.graduation.orderservice.dto.stock;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StockUpdateResponse {
    private boolean success;
    private String message;
    private List<String> details;
}
