package com.bootcamp.graduation.paymentservice.service;

import com.bootcamp.graduation.paymentservice.dto.PaymentRequest;
import com.bootcamp.graduation.paymentservice.dto.PaymentResponse;
import com.bootcamp.graduation.paymentservice.entity.Payment;
import com.bootcamp.graduation.paymentservice.entity.PaymentStatus;
import com.bootcamp.graduation.paymentservice.exception.PaymentNotFoundException;
import com.bootcamp.graduation.paymentservice.repository.PaymentRepository;
import com.bootcamp.graduation.paymentservice.service.provider.PaymentProvider;
import com.bootcamp.graduation.paymentservice.service.provider.PaymentProviderFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentProviderFactory providerFactory;

    @Override
    public PaymentResponse charge(PaymentRequest req) {
        PaymentProvider provider = providerFactory.getProvider();
        log.info("[PAYMENT] Charging via provider={}: orderId={}, amount={}",
                provider.name(), req.getOrderId(), req.getAmount());

        PaymentProvider.ProviderResult result = provider.charge(req);

        String cardNumber = req.getCardNumber();
        Payment payment = Payment.builder()
                .orderId(req.getOrderId())
                .username(req.getUsername())
                .amount(req.getAmount())
                .cardLastFour(cardNumber.substring(cardNumber.length() - 4))
                .status(result.success() ? PaymentStatus.SUCCESS : PaymentStatus.FAILED)
                .transactionId(result.transactionId())
                .message(result.message())
                .provider(provider.name())
                .build();

        Payment saved = paymentRepository.save(payment);
        log.info("[PAYMENT] Saved payment id={}, status={}", saved.getId(), saved.getStatus());

        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentResponse findById(Long id) {
        return paymentRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new PaymentNotFoundException(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponse> findByOrderId(Long orderId) {
        return paymentRepository.findByOrderId(orderId).stream()
                .map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponse> findAll() {
        return paymentRepository.findAll().stream()
                .map(this::toResponse).collect(Collectors.toList());
    }

    private PaymentResponse toResponse(Payment p) {
        PaymentResponse r = new PaymentResponse();
        r.setPaymentId(p.getId());
        r.setOrderId(p.getOrderId());
        r.setStatus(p.getStatus().name());
        r.setMessage(p.getMessage());
        r.setTransactionId(p.getTransactionId());
        return r;
    }
}
