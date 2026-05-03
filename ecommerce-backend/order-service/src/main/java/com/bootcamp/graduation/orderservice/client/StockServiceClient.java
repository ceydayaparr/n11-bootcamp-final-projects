package com.bootcamp.graduation.orderservice.client;

import com.bootcamp.graduation.orderservice.dto.stock.StockUpdateRequest;
import com.bootcamp.graduation.orderservice.dto.stock.StockUpdateResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "stock-service", path = "/api/stocks")
public interface StockServiceClient {

    @PostMapping("/commit")
    StockUpdateResponse commit(@RequestBody StockUpdateRequest req);

    @PostMapping("/release")
    StockUpdateResponse release(@RequestBody StockUpdateRequest req);
}
