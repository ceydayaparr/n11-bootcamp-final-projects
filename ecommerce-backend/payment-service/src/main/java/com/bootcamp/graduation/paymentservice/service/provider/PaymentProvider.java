package com.bootcamp.graduation.paymentservice.service.provider;

import com.bootcamp.graduation.paymentservice.dto.PaymentRequest;

public interface PaymentProvider {

    String name();

    ProviderResult charge(PaymentRequest req);

    record ProviderResult(boolean success, String transactionId, String message) {}
}
