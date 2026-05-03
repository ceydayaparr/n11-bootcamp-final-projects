package com.bootcamp.graduation.cartservice.controller;

import com.bootcamp.graduation.cartservice.dto.*;
import com.bootcamp.graduation.cartservice.service.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/carts")
@RequiredArgsConstructor
@Tag(name = "Shopping Cart", description = "User shopping cart operations")
public class CartController {

    private final CartService cartService;

    @PostMapping("/items")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Add item to cart",
            description = "Cart yoksa otomatik yaratılır. Aynı productId varsa quantity toplanır."
    )
    public CartResponse addItem(@Valid @RequestBody AddItemRequest req) {
        return cartService.addItem(req);
    }

    @GetMapping
    @Operation(summary = "Get cart by username", description = "Query parametresi: ?username=xxx")
    public CartResponse getCart(@RequestParam String username) {
        return cartService.getCart(username);
    }

    @PutMapping("/items/{productId}")
    @Operation(summary = "Update item quantity")
    public CartResponse updateItem(@RequestParam String username,
                                   @PathVariable Long productId,
                                   @Valid @RequestBody UpdateItemRequest req) {
        return cartService.updateItem(username, productId, req);
    }

    @DeleteMapping("/items/{productId}")
    @Operation(summary = "Remove item from cart")
    public CartResponse removeItem(@RequestParam String username,
                                   @PathVariable Long productId) {
        return cartService.removeItem(username, productId);
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Clear entire cart")
    public void clearCart(@RequestParam String username) {
        cartService.clearCart(username);
    }

    @PostMapping("/checkout")
    @Operation(
            summary = "Checkout cart",
            description = "Sepeti order-service'e gönderir (saga başlar). " +
                    "Başarılı olursa cart temizlenir. Order durumunu /api/orders/{id} ile takip et."
    )
    public CheckoutResponse checkout(@Valid @RequestBody CheckoutRequest req) {
        return cartService.checkout(req);
    }
}
