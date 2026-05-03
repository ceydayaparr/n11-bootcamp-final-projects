package com.bootcamp.graduation.stockservice.service;

import com.bootcamp.graduation.stockservice.dto.EventPayloads;
import com.bootcamp.graduation.stockservice.dto.StockUpdateRequest;
import com.bootcamp.graduation.stockservice.dto.StockUpdateResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class StockSagaHandler {

    private final StockDomainService stock;
    private final RabbitTemplate rabbit;

    @Value("${stock.rabbit.exchange}")
    private String exchange;

    @Value("${stock.rabbit.reservedRoutingKey}")
    private String reservedRoutingKey;

    @Value("${stock.rabbit.rejectedRoutingKey}")
    private String rejectedRoutingKey;

    @Transactional
    @RabbitListener(queues = "${stock.rabbit.reserveRequestedQueue}")
    public void handleReserveRequested(EventPayloads.StockReserveRequestedEvent event) {
        log.info("[SAGA] StockReserveRequestedEvent received: orderId={}, username={}, items={}",
                event.getOrderId(), event.getUsername(), event.getItems());

        StockUpdateRequest req = new StockUpdateRequest(
                event.getItems().stream()
                        .map(i -> new StockUpdateRequest.StockItem(i.getProductId(), i.getQuantity()))
                        .collect(Collectors.toList())
        );

        StockUpdateResponse resp = stock.reserve(req);

        if (resp.isSuccess()) {
            EventPayloads.StockReservedEvent reserved = new EventPayloads.StockReservedEvent(
                    event.getOrderId(), event.getUsername(), "Stock reserved successfully");
            rabbit.convertAndSend(exchange, reservedRoutingKey, reserved);
            log.info("[SAGA] Published StockReservedEvent: orderId={}", event.getOrderId());
        } else {
            EventPayloads.StockRejectedEvent rejected = new EventPayloads.StockRejectedEvent(
                    event.getOrderId(), event.getUsername(), resp.getMessage());
            rabbit.convertAndSend(exchange, rejectedRoutingKey, rejected);
            log.warn("[SAGA] Published StockRejectedEvent: orderId={}, reason={}",
                    event.getOrderId(), resp.getMessage());
        }
    }
}
