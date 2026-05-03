package com.bootcamp.graduation.paymentservice.service.provider;

import com.bootcamp.graduation.paymentservice.dto.PaymentRequest;
import com.iyzipay.Options;
import com.iyzipay.model.*;
import com.iyzipay.request.CreatePaymentRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Component("iyzicoPaymentProvider")
@Slf4j
public class IyzicoPaymentProvider implements PaymentProvider {

    @Value("${payment.iyzico.api-key}")
    private String apiKey;

    @Value("${payment.iyzico.secret-key}")
    private String secretKey;

    @Value("${payment.iyzico.base-url}")
    private String baseUrl;

    @Override
    public String name() { return "iyzico"; }

    @Override
    public ProviderResult charge(PaymentRequest req) {
        Options options = new Options();
        options.setApiKey(apiKey);
        options.setSecretKey(secretKey);
        options.setBaseUrl(baseUrl);

        CreatePaymentRequest request = new CreatePaymentRequest();
        request.setLocale(Locale.ENGLISH.getLanguage());
        request.setConversationId("order-" + req.getOrderId() + "-" + UUID.randomUUID());
        request.setPrice(req.getAmount());
        request.setPaidPrice(req.getAmount());
        request.setCurrency(Currency.TRY.name());
        request.setInstallment(1);
        request.setBasketId("B" + req.getOrderId());
        request.setPaymentChannel(PaymentChannel.WEB.name());
        request.setPaymentGroup(PaymentGroup.PRODUCT.name());

        PaymentCard card = new PaymentCard();
        card.setCardHolderName(req.getCardHolder());
        card.setCardNumber(req.getCardNumber());
        card.setExpireMonth(req.getExpiryMonth());
        card.setExpireYear(req.getExpiryYear());
        card.setCvc(req.getCvc());
        card.setRegisterCard(0);
        request.setPaymentCard(card);

        Buyer buyer = new Buyer();
        buyer.setId("BY" + req.getOrderId());
        buyer.setName(req.getCardHolder().split(" ")[0]);
        buyer.setSurname(req.getCardHolder().contains(" ")
                ? req.getCardHolder().split(" ", 2)[1] : "User");
        buyer.setGsmNumber("+905555555555");
        buyer.setEmail(req.getUsername() + "@example.com");
        buyer.setIdentityNumber("11111111111");
        buyer.setRegistrationAddress("Default address");
        buyer.setIp("85.34.78.112");
        buyer.setCity("Istanbul");
        buyer.setCountry("Turkey");
        request.setBuyer(buyer);

        Address address = new Address();
        address.setContactName(req.getCardHolder());
        address.setCity("Istanbul");
        address.setCountry("Turkey");
        address.setAddress("Default address");
        request.setShippingAddress(address);
        request.setBillingAddress(address);

        List<BasketItem> items = new ArrayList<>();
        BasketItem item = new BasketItem();
        item.setId("BI" + req.getOrderId());
        item.setName("Order #" + req.getOrderId());
        item.setCategory1("Order");
        item.setItemType(BasketItemType.PHYSICAL.name());
        item.setPrice(req.getAmount());
        items.add(item);
        request.setBasketItems(items);

        try {
            Payment payment = Payment.create(request, options);
            if ("success".equalsIgnoreCase(payment.getStatus())) {
                log.info("[IYZICO] Payment success: orderId={}, paymentId={}",
                        req.getOrderId(), payment.getPaymentId());
                return new ProviderResult(true, payment.getPaymentId(), "Iyzico payment approved");
            } else {
                log.warn("[IYZICO] Payment failed: orderId={}, errorMessage={}",
                        req.getOrderId(), payment.getErrorMessage());
                return new ProviderResult(false, null, "Iyzico rejected: " + payment.getErrorMessage());
            }
        } catch (Exception e) {
            log.error("[IYZICO] Exception during payment for orderId={}: {}", req.getOrderId(), e.getMessage());
            return new ProviderResult(false, null, "Iyzico error: " + e.getMessage());
        }
    }
}
