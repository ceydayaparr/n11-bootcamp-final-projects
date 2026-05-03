package com.bootcamp.graduation.orderservice.dto.payment;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class PaymentResponse {
    private Long paymentId;
    private Long orderId;
    private String status;
    private String message;
    private String transactionId;
}
