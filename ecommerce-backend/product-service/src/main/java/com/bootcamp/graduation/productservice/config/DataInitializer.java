package com.bootcamp.graduation.productservice.config;

import com.bootcamp.graduation.productservice.entity.Category;
import com.bootcamp.graduation.productservice.entity.Product;
import com.bootcamp.graduation.productservice.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.util.List;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataInitializer {

    @Bean
    public ApplicationRunner seedProducts(ProductRepository repo) {
        return args -> {
            if (repo.count() > 0) {
                log.info("Products already seeded ({}), skipping.", repo.count());
                return;
            }

            List<Product> seed = List.of(
                // ELECTRONICS (5)
                Product.builder().name("iPhone 15 Pro")
                    .description("Apple iPhone 15 Pro 256GB Titanyum kasa, A17 Pro işlemci, 48MP kamera")
                    .price(new BigDecimal("54999.00")).brand("Apple")
                    .imageUrl("https://images.unsplash.com/photo-1592750475338-74b7b21085ab?w=600")
                    .category(Category.ELECTRONICS).build(),
                Product.builder().name("MacBook Air M3")
                    .description("13-inç MacBook Air M3 çip 8GB RAM 256GB SSD, gümüş")
                    .price(new BigDecimal("42999.00")).brand("Apple")
                    .imageUrl("https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=600")
                    .category(Category.ELECTRONICS).build(),
                Product.builder().name("Sony WH-1000XM5")
                    .description("Kablosuz gürültü engelleme kulaklık, 30 saat pil ömrü")
                    .price(new BigDecimal("12999.00")).brand("Sony")
                    .imageUrl("https://images.unsplash.com/photo-1583394838336-acd977736f90?w=600")
                    .category(Category.ELECTRONICS).build(),
                Product.builder().name("Samsung Galaxy S24")
                    .description("Samsung Galaxy S24 Ultra 512GB, Snapdragon 8 Gen 3, S Pen dahil")
                    .price(new BigDecimal("48999.00")).brand("Samsung")
                    .imageUrl("https://images.unsplash.com/photo-1610945415295-d9bbf067e59c?w=600")
                    .category(Category.ELECTRONICS).build(),
                Product.builder().name("iPad Air M2")
                    .description("11-inç iPad Air M2 çip 128GB WiFi, uzay grisi")
                    .price(new BigDecimal("24999.00")).brand("Apple")
                    .imageUrl("https://images.unsplash.com/photo-1561154464-82e9adf32764?w=600")
                    .category(Category.ELECTRONICS).build(),

                // CLOTHING (4)
                Product.builder().name("Nike Air Force 1")
                    .description("Klasik beyaz spor ayakkabı, deri üst, dayanıklı taban")
                    .price(new BigDecimal("3299.00")).brand("Nike")
                    .imageUrl("https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=600")
                    .category(Category.CLOTHING).build(),
                Product.builder().name("Adidas Originals Hoodie")
                    .description("Klasik üç çizgili kapüşonlu sweatshirt, pamuklu")
                    .price(new BigDecimal("1899.00")).brand("Adidas")
                    .imageUrl("https://images.unsplash.com/photo-1556821840-3a63f95609a7?w=600")
                    .category(Category.CLOTHING).build(),
                Product.builder().name("Levi's 501 Original Jeans")
                    .description("Klasik düz kesim mavi kot pantolon, %100 pamuk")
                    .price(new BigDecimal("2499.00")).brand("Levi's")
                    .imageUrl("https://images.unsplash.com/photo-1542272604-787c3835535d?w=600")
                    .category(Category.CLOTHING).build(),
                Product.builder().name("Zara Wool Coat")
                    .description("Yün karışımı uzun kaban, kışlık, antrasit gri")
                    .price(new BigDecimal("3999.00")).brand("Zara")
                    .imageUrl("https://images.unsplash.com/photo-1539533018447-63fcce2678e3?w=600")
                    .category(Category.CLOTHING).build(),

                // BOOKS (3)
                Product.builder().name("Clean Code")
                    .description("Robert C. Martin - Yazılım ustalığı el kitabı, çevik yazılım")
                    .price(new BigDecimal("450.00")).brand("Pearson")
                    .imageUrl("https://images.unsplash.com/photo-1532012197267-da84d127e765?w=600")
                    .category(Category.BOOKS).build(),
                Product.builder().name("Designing Data-Intensive Applications")
                    .description("Martin Kleppmann - Modern veri sistemleri tasarımı")
                    .price(new BigDecimal("680.00")).brand("O'Reilly")
                    .imageUrl("https://images.unsplash.com/photo-1544947950-fa07a98d237f?w=600")
                    .category(Category.BOOKS).build(),
                Product.builder().name("The Pragmatic Programmer")
                    .description("David Thomas, Andrew Hunt - Yolculuğunuza ustalık katın")
                    .price(new BigDecimal("520.00")).brand("Addison-Wesley")
                    .imageUrl("https://images.unsplash.com/photo-1543002588-bfa74002ed7e?w=600")
                    .category(Category.BOOKS).build(),

                // SPORTS (3)
                Product.builder().name("Wilson Pro Staff Tennis Racket")
                    .description("Profesyonel tenis raketi, 315g, 16x19 string pattern")
                    .price(new BigDecimal("2799.00")).brand("Wilson")
                    .imageUrl("https://images.unsplash.com/photo-1622279457486-62dcc4a431d6?w=600")
                    .category(Category.SPORTS).build(),
                Product.builder().name("Decathlon Yoga Mat")
                    .description("8mm kalınlık kaymaz yoga matı, 183x61cm")
                    .price(new BigDecimal("449.00")).brand("Decathlon")
                    .imageUrl("https://images.unsplash.com/photo-1601925260368-ae2f83cf8b7f?w=600")
                    .category(Category.SPORTS).build(),
                Product.builder().name("Spalding NBA Basketbol Topu")
                    .description("Resmi maç topu, deri kaplama, no:7")
                    .price(new BigDecimal("899.00")).brand("Spalding")
                    .imageUrl("https://images.unsplash.com/photo-1546519638-68e109498ffc?w=600")
                    .category(Category.SPORTS).build(),

                // HOME (3)
                Product.builder().name("Philips Hue Akıllı Ampul Seti")
                    .description("3 adet renkli LED akıllı ampul + köprü, sesli kontrol")
                    .price(new BigDecimal("1799.00")).brand("Philips")
                    .imageUrl("https://images.unsplash.com/photo-1565814329452-e1efa11c5b89?w=600")
                    .category(Category.HOME).build(),
                Product.builder().name("Dyson V15 Şarjlı Süpürge")
                    .description("Lazer toz algılama, 60dk pil, HEPA filtre")
                    .price(new BigDecimal("18999.00")).brand("Dyson")
                    .imageUrl("https://images.unsplash.com/photo-1558317374-067fb5f30001?w=600")
                    .category(Category.HOME).build(),
                Product.builder().name("Nespresso Vertuo Plus")
                    .description("Otomatik espresso & filtre kahve makinesi, 5 boy")
                    .price(new BigDecimal("3299.00")).brand("Nespresso")
                    .imageUrl("https://images.unsplash.com/photo-1495474472287-4d71bcdd2085?w=600")
                    .category(Category.HOME).build()
            );

            repo.saveAll(seed);
            log.info("✅ Seeded {} products with real Unsplash images", seed.size());
        };
    }
}
