package com.bootcamp.graduation.orderservice.saga;

import com.bootcamp.graduation.orderservice.client.PaymentServiceClient;
import com.bootcamp.graduation.orderservice.client.StockServiceClient;
import com.bootcamp.graduation.orderservice.dto.payment.PaymentRequest;
import com.bootcamp.graduation.orderservice.dto.payment.PaymentResponse;
import com.bootcamp.graduation.orderservice.dto.stock.StockRejectedEvent;
import com.bootcamp.graduation.orderservice.dto.stock.StockReservedEvent;
import com.bootcamp.graduation.orderservice.dto.stock.StockUpdateRequest;
import com.bootcamp.graduation.orderservice.dto.stock.StockUpdateResponse;
import com.bootcamp.graduation.orderservice.entity.Order;
import com.bootcamp.graduation.orderservice.entity.OrderStatus;
import com.bootcamp.graduation.orderservice.repository.OrderRepository;
import com.bootcamp.graduation.orderservice.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderSagaListener {

    private final OrderRepository orderRepository;
    private final OrderService orderService;
    private final PaymentCardStore cardStore;
    private final StockServiceClient stockClient;
    private final PaymentServiceClient paymentClient;

    /**
     * Stock REZERVE EDİLDİ — payment'a geç.
     */
    @Transactional
    @RabbitListener(queues = "${order.rabbit.reservedQueue}")
    public void onStockReserved(StockReservedEvent event) {
        log.info("[SAGA] StockReservedEvent received: orderId={}", event.getOrderId());

        Order order = orderRepository.findByIdWithItems(event.getOrderId()).orElse(null);
        if (order == null) {
            log.error("[SAGA] Order not found: id={}", event.getOrderId());
            return;
        }
        order.getItems().size(); // lazy collection'ı transaction içinde zorla init et

        orderService.updateStatus(order.getId(), OrderStatus.STOCK_RESERVED, null);

        PaymentCardStore.CardInfo card = cardStore.get(order.getId());
        if (card == null) {
            log.error("[SAGA] Card info missing for orderId={}", order.getId());
            compensateStock(order);
            orderService.updateStatus(order.getId(), OrderStatus.PAYMENT_FAILED, "Card info missing");
            return;
        }

        PaymentRequest paymentReq = new PaymentRequest();
        paymentReq.setOrderId(order.getId());
        paymentReq.setUsername(order.getUsername());
        paymentReq.setAmount(order.getTotalAmount());
        paymentReq.setCardNumber(card.cardNumber());
        paymentReq.setCardHolder(card.cardHolder());
        paymentReq.setExpiryMonth(card.expiryMonth());
        paymentReq.setExpiryYear(card.expiryYear());
        paymentReq.setCvc(card.cvc());

        try {
            PaymentResponse resp = paymentClient.charge(paymentReq);
            log.info("[SAGA] Payment response: orderId={}, status={}", order.getId(), resp.getStatus());

            if ("SUCCESS".equalsIgnoreCase(resp.getStatus())) {
                orderService.updateStatus(order.getId(), OrderStatus.PAID, null);
                StockUpdateRequest commitReq = buildStockUpdateRequest(order);
                StockUpdateResponse commitResp = stockClient.commit(commitReq);
                if (commitResp.isSuccess()) {
                    orderService.updateStatus(order.getId(), OrderStatus.COMPLETED, null);
                    cardStore.evict(order.getId());
                    log.info("[SAGA] Order COMPLETED: id={}", order.getId());
                } else {
                    orderService.updateStatus(order.getId(), OrderStatus.PAYMENT_FAILED,
                            "Stock commit failed: " + commitResp.getMessage());
                }
            } else {
                compensateStock(order);
                orderService.updateStatus(order.getId(), OrderStatus.PAYMENT_FAILED,
                        "Payment rejected: " + resp.getMessage());
                cardStore.evict(order.getId());
            }
        } catch (Exception e) {
            log.error("[SAGA] Payment service error for orderId={}: {}", order.getId(), e.getMessage());
            compensateStock(order);
            orderService.updateStatus(order.getId(), OrderStatus.PAYMENT_FAILED,
                    "Payment service unavailable: " + e.getMessage());
            cardStore.evict(order.getId());
        }
    }

    /**
     * Stock ReddEdildi — order'ı iptal et.
     */
    @Transactional
    @RabbitListener(queues = "${order.rabbit.rejectedQueue}")
    public void onStockRejected(StockRejectedEvent event) {
        log.warn("[SAGA] StockRejectedEvent received: orderId={}, reason={}",
                event.getOrderId(), event.getMessage());
        orderService.updateStatus(event.getOrderId(), OrderStatus.STOCK_REJECTED, event.getMessage());
        cardStore.evict(event.getOrderId());
    }

    private void compensateStock(Order order) {
        try {
            StockUpdateRequest releaseReq = buildStockUpdateRequest(order);
            stockClient.release(releaseReq);
            log.info("[SAGA] Stock released for orderId={}", order.getId());
        } catch (Exception e) {
            log.error("[SAGA] Stock release FAILED for orderId={}: {}", order.getId(), e.getMessage());
        }
    }

    private StockUpdateRequest buildStockUpdateRequest(Order order) {
        StockUpdateRequest req = new StockUpdateRequest();
        req.setItems(order.getItems().stream()
                .map(i -> new StockUpdateRequest.StockItem(i.getProductId(), i.getQuantity()))
                .collect(Collectors.toList()));
        return req;
    }
}
