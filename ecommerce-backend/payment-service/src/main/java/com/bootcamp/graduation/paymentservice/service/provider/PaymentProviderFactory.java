package com.bootcamp.graduation.paymentservice.service.provider;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentProviderFactory {

    private final List<PaymentProvider> providers;

    @Value("${payment.provider}")
    private String selectedProvider;

    public PaymentProvider getProvider() {
        return providers.stream()
                .filter(p -> p.name().equalsIgnoreCase(selectedProvider))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "Payment provider not found: " + selectedProvider));
    }

    public String getSelectedProviderName() {
        return selectedProvider;
    }
}
