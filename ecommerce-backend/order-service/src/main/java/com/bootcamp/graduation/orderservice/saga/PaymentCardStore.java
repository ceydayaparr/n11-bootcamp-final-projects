package com.bootcamp.graduation.orderservice.saga;

import com.bootcamp.graduation.orderservice.dto.CreateOrderRequest;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Kart bilgilerini orderId bazında RAM'de tutar.
 * Kart DB'ye yazılmamalı (PCI-DSS). Saga akışında CREATED->PAID geçişinde kullanılır.
 * COMPLETED/FAILED olunca evict ile temizlenir.
 * Production'da: Vault veya tokenization servisi kullanılmalı.
 */
@Component
public class PaymentCardStore {

    private final Map<Long, CardInfo> store = new ConcurrentHashMap<>();

    public void put(Long orderId, CreateOrderRequest req) {
        store.put(orderId, new CardInfo(
                req.getCardNumber(), req.getCardHolder(),
                req.getExpiryMonth(), req.getExpiryYear(), req.getCvc()
        ));
    }

    public CardInfo get(Long orderId) {
        return store.get(orderId);
    }

    public void evict(Long orderId) {
        store.remove(orderId);
    }

    public record CardInfo(String cardNumber, String cardHolder,
                           String expiryMonth, String expiryYear, String cvc) {}
}
