package com.bootcamp.graduation.orderservice.repository;

import com.bootcamp.graduation.orderservice.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
}
