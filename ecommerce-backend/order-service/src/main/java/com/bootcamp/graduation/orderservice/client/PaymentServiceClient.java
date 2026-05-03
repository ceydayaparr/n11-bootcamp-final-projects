package com.bootcamp.graduation.orderservice.client;

import com.bootcamp.graduation.orderservice.dto.payment.PaymentRequest;
import com.bootcamp.graduation.orderservice.dto.payment.PaymentResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "payment-service", path = "/api/payments")
public interface PaymentServiceClient {

    @PostMapping("/charge")
    PaymentResponse charge(@RequestBody PaymentRequest req);
}
