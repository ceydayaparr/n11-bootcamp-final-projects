package com.bootcamp.graduation.orderservice.service;

import com.bootcamp.graduation.orderservice.dto.CreateOrderRequest;
import com.bootcamp.graduation.orderservice.dto.OrderResponse;
import com.bootcamp.graduation.orderservice.entity.OrderStatus;

import java.util.List;

public interface OrderService {
    OrderResponse createOrder(CreateOrderRequest req);
    OrderResponse findById(Long id);
    List<OrderResponse> findByUsername(String username);
    List<OrderResponse> findAll();
    void updateStatus(Long orderId, OrderStatus status, String reason);
}
