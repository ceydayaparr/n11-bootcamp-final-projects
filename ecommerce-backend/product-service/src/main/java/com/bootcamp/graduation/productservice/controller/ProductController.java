package com.bootcamp.graduation.productservice.controller;

import com.bootcamp.graduation.productservice.dto.ProductRequest;
import com.bootcamp.graduation.productservice.dto.ProductResponse;
import com.bootcamp.graduation.productservice.dto.ProductUpdateRequest;
import com.bootcamp.graduation.productservice.entity.Category;
import com.bootcamp.graduation.productservice.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Tag(name = "Products", description = "Product catalog management with pagination & filtering")
public class ProductController {

    private final ProductService productService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create new product")
    public ProductResponse create(@Valid @RequestBody ProductRequest req) {
        return productService.create(req);
    }

    @GetMapping
    @Operation(
            summary = "List products with pagination",
            description = "Supports pagination (?page=0&size=20) and sorting (?sort=price,asc). " +
                    "Optional filters: category=ELECTRONICS or search=keyword. " +
                    "Default: page=0, size=20, sort=createdAt,desc"
    )
    public Page<ProductResponse> findAll(
            @Parameter(description = "Filter by category (optional)")
            @RequestParam(required = false) Category category,

            @Parameter(description = "Search by name keyword (optional)")
            @RequestParam(required = false) String search,

            @PageableDefault(size = 12, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable) {
        if (search != null && !search.isBlank()) {
            return productService.search(search, pageable);
        }
        if (category != null) {
            return productService.findByCategory(category, pageable);
        }
        return productService.findAll(pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get product by ID")
    public ProductResponse findById(@PathVariable Long id) {
        return productService.findById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update product")
    public ProductResponse update(@PathVariable Long id,
                                  @RequestBody ProductUpdateRequest req) {
        return productService.update(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete product")
    public void delete(@PathVariable Long id) {
        productService.delete(id);
    }
}
