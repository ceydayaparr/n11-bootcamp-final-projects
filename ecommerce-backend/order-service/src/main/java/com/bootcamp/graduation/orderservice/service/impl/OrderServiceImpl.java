package com.bootcamp.graduation.orderservice.service.impl;

import com.bootcamp.graduation.orderservice.dto.CreateOrderRequest;
import com.bootcamp.graduation.orderservice.dto.OrderItemDto;
import com.bootcamp.graduation.orderservice.dto.OrderResponse;
import com.bootcamp.graduation.orderservice.dto.stock.StockReserveRequestedEvent;
import com.bootcamp.graduation.orderservice.entity.Order;
import com.bootcamp.graduation.orderservice.entity.OrderItem;
import com.bootcamp.graduation.orderservice.entity.OrderStatus;
import com.bootcamp.graduation.orderservice.exception.OrderNotFoundException;
import com.bootcamp.graduation.orderservice.repository.OrderRepository;
import com.bootcamp.graduation.orderservice.saga.PaymentCardStore;
import com.bootcamp.graduation.orderservice.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final RabbitTemplate rabbitTemplate;
    private final PaymentCardStore cardStore;

    @Value("${stock.rabbit.exchange}")
    private String stockExchange;

    @Value("${stock.rabbit.reserveRequestedRoutingKey}")
    private String reserveRequestedRoutingKey;

    @Override
    @Transactional
    public OrderResponse createOrder(CreateOrderRequest req) {
        BigDecimal total = req.getItems().stream()
                .map(i -> i.getUnitPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Order order = Order.builder()
                .username(req.getUsername())
                .status(OrderStatus.CREATED)
                .totalAmount(total)
                .items(new ArrayList<>())
                .build();

        for (OrderItemDto dto : req.getItems()) {
            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProductId(dto.getProductId());
            item.setProductName(dto.getProductName());
            item.setQuantity(dto.getQuantity());
            item.setUnitPrice(dto.getUnitPrice());
            item.setTotalPrice(dto.getUnitPrice().multiply(BigDecimal.valueOf(dto.getQuantity())));
            order.getItems().add(item);
        }

        Order saved = orderRepository.save(order);
        log.info("[ORDER] Created orderId={}, username={}, total={}",
                saved.getId(), saved.getUsername(), saved.getTotalAmount());

        // Kart bilgisini RAM'e kaydet
        cardStore.put(saved.getId(), req);

        // Stock'a reserve event yayınla
        StockReserveRequestedEvent event = new StockReserveRequestedEvent(
                saved.getId(),
                saved.getUsername(),
                saved.getItems().stream()
                        .map(i -> new StockReserveRequestedEvent.Item(i.getProductId(), i.getQuantity()))
                        .collect(Collectors.toList())
        );
        rabbitTemplate.convertAndSend(stockExchange, reserveRequestedRoutingKey, event);
        log.info("[SAGA] Published StockReserveRequestedEvent for orderId={}", saved.getId());

        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse findById(Long id) {
        return orderRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> findByUsername(String username) {
        return orderRepository.findByUsername(username).stream()
                .map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> findAll() {
        return orderRepository.findAll().stream()
                .map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void updateStatus(Long orderId, OrderStatus status, String reason) {
        Order o = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
        o.setStatus(status);
        if (reason != null) o.setFailureReason(reason);
        orderRepository.save(o);
        log.info("[ORDER] Status updated orderId={}, status={}, reason={}", orderId, status, reason);
    }

    private OrderResponse toResponse(Order o) {
        return OrderResponse.builder()
                .id(o.getId())
                .username(o.getUsername())
                .status(o.getStatus())
                .totalAmount(o.getTotalAmount())
                .items(o.getItems().stream().map(i -> {
                    OrderItemDto d = new OrderItemDto();
                    d.setProductId(i.getProductId());
                    d.setProductName(i.getProductName());
                    d.setQuantity(i.getQuantity());
                    d.setUnitPrice(i.getUnitPrice());
                    return d;
                }).collect(Collectors.toList()))
                .createdAt(o.getCreatedAt())
                .failureReason(o.getFailureReason())
                .build();
    }
}
