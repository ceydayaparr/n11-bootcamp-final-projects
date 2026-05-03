package com.bootcamp.graduation.paymentservice.controller;

import com.bootcamp.graduation.paymentservice.dto.PaymentRequest;
import com.bootcamp.graduation.paymentservice.dto.PaymentResponse;
import com.bootcamp.graduation.paymentservice.service.PaymentService;
import com.bootcamp.graduation.paymentservice.service.provider.PaymentProviderFactory;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;
    private final PaymentProviderFactory providerFactory;

    @PostMapping("/charge")
    public PaymentResponse charge(@Valid @RequestBody PaymentRequest req) {
        return paymentService.charge(req);
    }

    @GetMapping
    public List<PaymentResponse> findAll(@RequestParam(required = false) Long orderId) {
        if (orderId != null) return paymentService.findByOrderId(orderId);
        return paymentService.findAll();
    }

    @GetMapping("/{id}")
    public PaymentResponse findById(@PathVariable Long id) {
        return paymentService.findById(id);
    }

    @GetMapping("/provider")
    public Map<String, String> currentProvider() {
        return Map.of("provider", providerFactory.getSelectedProviderName());
    }
}
