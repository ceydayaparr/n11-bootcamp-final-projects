package com.bootcamp.graduation.stockservice.controller;

import com.bootcamp.graduation.stockservice.dto.*;
import com.bootcamp.graduation.stockservice.service.StockDomainService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stocks")
@RequiredArgsConstructor
public class StockController {

    private final StockDomainService stockService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductStockResponse createOrUpdate(@Valid @RequestBody ProductStockRequest req) {
        return stockService.createOrUpdate(req);
    }

    @GetMapping
    public List<ProductStockResponse> findAll() {
        return stockService.findAll();
    }

    @GetMapping("/{productId}")
    public ProductStockResponse findByProductId(@PathVariable Long productId) {
        return stockService.findByProductId(productId);
    }

    @PostMapping("/reserve")
    public ResponseEntity<StockUpdateResponse> reserve(@RequestBody StockUpdateRequest req) {
        StockUpdateResponse resp = stockService.reserve(req);
        return resp.isSuccess() ? ResponseEntity.ok(resp) : ResponseEntity.status(409).body(resp);
    }

    @PostMapping("/release")
    public StockUpdateResponse release(@RequestBody StockUpdateRequest req) {
        return stockService.release(req);
    }

    @PostMapping("/commit")
    public StockUpdateResponse commit(@RequestBody StockUpdateRequest req) {
        return stockService.commit(req);
    }

    @PostMapping("/decrease")
    public StockUpdateResponse decrease(@RequestBody StockUpdateRequest req) {
        return stockService.decrease(req);
    }

    @PostMapping("/increase")
    public StockUpdateResponse increase(@RequestBody StockUpdateRequest req) {
        return stockService.increase(req);
    }
}
