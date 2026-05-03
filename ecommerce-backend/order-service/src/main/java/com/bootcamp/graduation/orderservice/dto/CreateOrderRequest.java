package com.bootcamp.graduation.orderservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class CreateOrderRequest {

    @NotBlank
    private String username;

    @NotEmpty
    @Valid
    private List<OrderItemDto> items;

    // Kart bilgileri - DB'ye kaydedilmez, RAM'de geçici tutulur
    @NotBlank
    private String cardNumber;

    @NotBlank
    private String cardHolder;

    @NotBlank
    private String expiryMonth;

    @NotBlank
    private String expiryYear;

    @NotBlank
    private String cvc;
}
