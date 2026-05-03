package com.bootcamp.graduation.paymentservice.service.provider;

import com.bootcamp.graduation.paymentservice.dto.PaymentRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component("mockPaymentProvider")
@Slf4j
public class MockPaymentProvider implements PaymentProvider {

    @Override
    public String name() { return "mock"; }

    /**
     * Son hane '4' -> FAIL, diğer tüm durumlar -> SUCCESS.
     */
    @Override
    public ProviderResult charge(PaymentRequest req) {
        String cardNumber = req.getCardNumber();
        log.info("[MOCK-PAYMENT] Charging orderId={}, amount={}, cardLast4={}",
                req.getOrderId(), req.getAmount(),
                cardNumber.substring(cardNumber.length() - 4));

        char lastDigit = cardNumber.charAt(cardNumber.length() - 1);
        if (lastDigit == '4') {
            return new ProviderResult(false, null,
                    "Mock payment rejected: card declined (test scenario - last digit 4)");
        }
        String txId = "MOCK-" + UUID.randomUUID().toString().substring(0, 8);
        return new ProviderResult(true, txId, "Mock payment approved");
    }
}
