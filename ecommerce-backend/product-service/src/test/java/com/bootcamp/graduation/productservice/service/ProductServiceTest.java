package com.bootcamp.graduation.productservice.service;

import com.bootcamp.graduation.productservice.dto.ProductRequest;
import com.bootcamp.graduation.productservice.dto.ProductResponse;
import com.bootcamp.graduation.productservice.entity.Category;
import com.bootcamp.graduation.productservice.entity.Product;
import com.bootcamp.graduation.productservice.exception.ProductNotFoundException;
import com.bootcamp.graduation.productservice.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProductService Unit Tests")
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    private Product sampleProduct;

    @BeforeEach
    void setUp() {
        sampleProduct = Product.builder()
                .id(1L)
                .name("Test Product")
                .description("Test description")
                .price(new BigDecimal("100.00"))
                .brand("TestBrand")
                .category(Category.ELECTRONICS)
                .build();
    }

    @Test
    @DisplayName("findById returns product when exists")
    void findById_whenProductExists_returnsProduct() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));

        ProductResponse result = productService.findById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Test Product");
        assertThat(result.getPrice()).isEqualByComparingTo("100.00");
        verify(productRepository).findById(1L);
    }

    @Test
    @DisplayName("findById throws ProductNotFoundException when product not found")
    void findById_whenProductNotExists_throwsException() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.findById(99L))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("create persists product and returns response")
    void create_persistsProductAndReturnsResponse() {
        ProductRequest req = new ProductRequest();
        req.setName("New Product");
        req.setDescription("Desc");
        req.setPrice(new BigDecimal("250.00"));
        req.setBrand("Brand");
        req.setImageUrl("url");
        req.setCategory(Category.BOOKS);
        when(productRepository.save(any(Product.class))).thenReturn(sampleProduct);

        ProductResponse result = productService.create(req);

        assertThat(result).isNotNull();
        verify(productRepository).save(any(Product.class));
    }

    @Test
    @DisplayName("delete throws when product not found")
    void delete_whenProductNotExists_throwsException() {
        when(productRepository.existsById(42L)).thenReturn(false);

        assertThatThrownBy(() -> productService.delete(42L))
                .isInstanceOf(ProductNotFoundException.class);
    }
}
