package com.bootcamp.graduation.stockservice.service;

import com.bootcamp.graduation.stockservice.entity.ProductStock;
import com.bootcamp.graduation.stockservice.repository.ProductStockRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class StockInitDataRunner {

    @Bean
    public ApplicationRunner seedStocks(ProductStockRepository repo) {
        return args -> {
            if (repo.count() > 0) {
                log.info("Stocks already seeded ({}), skipping.", repo.count());
                return;
            }
            // 18 ürünün stoğu - product-service'teki ID'lerle 1:1 eşleşir
            List<ProductStock> seed = List.of(
                // ELECTRONICS (id 1-5)
                ProductStock.builder().productId(1L).productName("iPhone 15 Pro").availableQuantity(50).reservedQuantity(0).build(),
                ProductStock.builder().productId(2L).productName("MacBook Air M3").availableQuantity(30).reservedQuantity(0).build(),
                ProductStock.builder().productId(3L).productName("Sony WH-1000XM5").availableQuantity(75).reservedQuantity(0).build(),
                ProductStock.builder().productId(4L).productName("Samsung Galaxy S24").availableQuantity(40).reservedQuantity(0).build(),
                ProductStock.builder().productId(5L).productName("iPad Air M2").availableQuantity(60).reservedQuantity(0).build(),

                // CLOTHING (id 6-9)
                ProductStock.builder().productId(6L).productName("Nike Air Force 1").availableQuantity(100).reservedQuantity(0).build(),
                ProductStock.builder().productId(7L).productName("Adidas Originals Hoodie").availableQuantity(80).reservedQuantity(0).build(),
                ProductStock.builder().productId(8L).productName("Levi's 501 Original Jeans").availableQuantity(120).reservedQuantity(0).build(),
                ProductStock.builder().productId(9L).productName("Zara Wool Coat").availableQuantity(50).reservedQuantity(0).build(),

                // BOOKS (id 10-12)
                ProductStock.builder().productId(10L).productName("Clean Code").availableQuantity(200).reservedQuantity(0).build(),
                ProductStock.builder().productId(11L).productName("Designing Data-Intensive Applications").availableQuantity(150).reservedQuantity(0).build(),
                ProductStock.builder().productId(12L).productName("The Pragmatic Programmer").availableQuantity(180).reservedQuantity(0).build(),

                // SPORTS (id 13-15)
                ProductStock.builder().productId(13L).productName("Wilson Pro Staff Tennis Racket").availableQuantity(40).reservedQuantity(0).build(),
                ProductStock.builder().productId(14L).productName("Decathlon Yoga Mat").availableQuantity(150).reservedQuantity(0).build(),
                ProductStock.builder().productId(15L).productName("Spalding NBA Basketbol Topu").availableQuantity(100).reservedQuantity(0).build(),

                // HOME (id 16-18)
                ProductStock.builder().productId(16L).productName("Philips Hue Akıllı Ampul Seti").availableQuantity(70).reservedQuantity(0).build(),
                ProductStock.builder().productId(17L).productName("Dyson V15 Şarjlı Süpürge").availableQuantity(25).reservedQuantity(0).build(),
                ProductStock.builder().productId(18L).productName("Nespresso Vertuo Plus").availableQuantity(60).reservedQuantity(0).build()
            );
            repo.saveAll(seed);
            log.info("✅ Seeded {} product stocks", seed.size());
        };
    }
}
