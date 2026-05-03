package com.bootcamp.graduation.stockservice.service;

import com.bootcamp.graduation.stockservice.dto.*;
import com.bootcamp.graduation.stockservice.entity.ProductStock;
import com.bootcamp.graduation.stockservice.exception.InsufficientStockException;
import com.bootcamp.graduation.stockservice.exception.ProductStockNotFoundException;
import com.bootcamp.graduation.stockservice.repository.ProductStockRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class StockDomainService {

    private final ProductStockRepository repo;

    /**
     * Atomic reserve: if any item fails, nothing is saved (transaction rolls back).
     */
    @Transactional
    public StockUpdateResponse reserve(StockUpdateRequest req) {
        log.info("[STOCK] Reserve request: items={}", req.getItems());
        List<String> issues = new ArrayList<>();
        List<ProductStock> toSave = new ArrayList<>();

        for (StockUpdateRequest.StockItem item : req.getItems()) {
            ProductStock ps = repo.findByIdForUpdate(item.getProductId()).orElse(null);
            if (ps == null) {
                issues.add("ProductId " + item.getProductId() + " not found in stock");
                continue;
            }
            if (ps.getAvailableQuantity() < item.getQuantity()) {
                issues.add(String.format("ProductId %d insufficient: requested=%d, available=%d",
                        item.getProductId(), item.getQuantity(), ps.getAvailableQuantity()));
                continue;
            }
            ps.setAvailableQuantity(ps.getAvailableQuantity() - item.getQuantity());
            ps.setReservedQuantity(ps.getReservedQuantity() + item.getQuantity());
            toSave.add(ps);
        }

        if (!issues.isEmpty()) {
            log.warn("[STOCK] Reserve REJECTED: {}", issues);
            return new StockUpdateResponse(false, "Stock reservation failed", issues);
        }

        repo.saveAll(toSave);
        log.info("[STOCK] Reserved successfully: {} items", toSave.size());
        return new StockUpdateResponse(true, "Stock reserved", List.of());
    }

    /**
     * Release: compensation step — moves reserved qty back to available.
     */
    @Transactional
    public StockUpdateResponse release(StockUpdateRequest req) {
        log.info("[STOCK] Release request: items={}", req.getItems());
        for (StockUpdateRequest.StockItem item : req.getItems()) {
            ProductStock ps = repo.findByIdForUpdate(item.getProductId())
                    .orElseThrow(() -> new ProductStockNotFoundException(item.getProductId()));
            int releaseQty = Math.min(item.getQuantity(), ps.getReservedQuantity());
            ps.setReservedQuantity(ps.getReservedQuantity() - releaseQty);
            ps.setAvailableQuantity(ps.getAvailableQuantity() + releaseQty);
            repo.save(ps);
        }
        return new StockUpdateResponse(true, "Stock released", List.of());
    }

    /**
     * Commit: payment succeeded — remove from reserved (already deducted from available at reserve time).
     */
    @Transactional
    public StockUpdateResponse commit(StockUpdateRequest req) {
        log.info("[STOCK] Commit request: items={}", req.getItems());
        for (StockUpdateRequest.StockItem item : req.getItems()) {
            ProductStock ps = repo.findByIdForUpdate(item.getProductId())
                    .orElseThrow(() -> new ProductStockNotFoundException(item.getProductId()));
            int commitQty = Math.min(item.getQuantity(), ps.getReservedQuantity());
            ps.setReservedQuantity(ps.getReservedQuantity() - commitQty);
            repo.save(ps);
        }
        return new StockUpdateResponse(true, "Stock committed", List.of());
    }

    /**
     * Direct decrease without saga (admin use).
     */
    @Transactional
    public StockUpdateResponse decrease(StockUpdateRequest req) {
        for (StockUpdateRequest.StockItem item : req.getItems()) {
            ProductStock ps = repo.findByIdForUpdate(item.getProductId())
                    .orElseThrow(() -> new ProductStockNotFoundException(item.getProductId()));
            if (ps.getAvailableQuantity() < item.getQuantity()) {
                throw new InsufficientStockException(item.getProductId(),
                        item.getQuantity(), ps.getAvailableQuantity());
            }
            ps.setAvailableQuantity(ps.getAvailableQuantity() - item.getQuantity());
            repo.save(ps);
        }
        return new StockUpdateResponse(true, "Stock decreased", List.of());
    }

    /**
     * Direct increase (admin use).
     */
    @Transactional
    public StockUpdateResponse increase(StockUpdateRequest req) {
        for (StockUpdateRequest.StockItem item : req.getItems()) {
            ProductStock ps = repo.findByIdForUpdate(item.getProductId())
                    .orElseThrow(() -> new ProductStockNotFoundException(item.getProductId()));
            ps.setAvailableQuantity(ps.getAvailableQuantity() + item.getQuantity());
            repo.save(ps);
        }
        return new StockUpdateResponse(true, "Stock increased", List.of());
    }

    @Transactional
    public ProductStockResponse createOrUpdate(ProductStockRequest req) {
        ProductStock ps = repo.findById(req.getProductId())
                .orElse(ProductStock.builder()
                        .productId(req.getProductId())
                        .reservedQuantity(0)
                        .build());
        ps.setProductName(req.getProductName());
        ps.setAvailableQuantity(req.getAvailableQuantity());
        return toResponse(repo.save(ps));
    }

    @Transactional(readOnly = true)
    public List<ProductStockResponse> findAll() {
        return repo.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ProductStockResponse findByProductId(Long productId) {
        return repo.findById(productId)
                .map(this::toResponse)
                .orElseThrow(() -> new ProductStockNotFoundException(productId));
    }

    private ProductStockResponse toResponse(ProductStock ps) {
        ProductStockResponse r = new ProductStockResponse();
        r.setProductId(ps.getProductId());
        r.setProductName(ps.getProductName());
        r.setAvailableQuantity(ps.getAvailableQuantity());
        r.setReservedQuantity(ps.getReservedQuantity());
        return r;
    }
}
