package com.bootcamp.graduation.cartservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = "order-service", path = "/api/orders")
public interface OrderServiceClient {

    @PostMapping
    Map<String, Object> createOrder(@RequestBody Map<String, Object> req);
}
