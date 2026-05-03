package com.bootcamp.graduation.paymentservice.service;

import com.bootcamp.graduation.paymentservice.dto.PaymentRequest;
import com.bootcamp.graduation.paymentservice.dto.PaymentResponse;

import java.util.List;

public interface PaymentService {
    PaymentResponse charge(PaymentRequest req);
    PaymentResponse findById(Long id);
    List<PaymentResponse> findByOrderId(Long orderId);
    List<PaymentResponse> findAll();
}
