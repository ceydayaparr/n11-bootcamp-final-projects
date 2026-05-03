package com.bootcamp.graduation.cartservice.repository;

import com.bootcamp.graduation.cartservice.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
}
