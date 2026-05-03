package com.bootcamp.graduation.cartservice.service;

import com.bootcamp.graduation.cartservice.client.OrderServiceClient;
import com.bootcamp.graduation.cartservice.dto.*;
import com.bootcamp.graduation.cartservice.entity.Cart;
import com.bootcamp.graduation.cartservice.entity.CartItem;
import com.bootcamp.graduation.cartservice.exception.BusinessException;
import com.bootcamp.graduation.cartservice.exception.CartItemNotFoundException;
import com.bootcamp.graduation.cartservice.exception.CartNotFoundException;
import com.bootcamp.graduation.cartservice.repository.CartRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CartService {

    private final CartRepository cartRepository;
    private final OrderServiceClient orderClient;

    /**
     * Sepete ürün ekle. Cart yoksa otomatik yaratılır.
     * Aynı productId varsa quantity toplanır.
     */
    public CartResponse addItem(AddItemRequest req) {
        Cart cart = cartRepository.findByUsernameWithItems(req.getUsername())
                .orElseGet(() -> createNewCart(req.getUsername()));

        Optional<CartItem> existing = cart.getItems().stream()
                .filter(i -> i.getProductId().equals(req.getProductId()))
                .findFirst();

        if (existing.isPresent()) {
            CartItem item = existing.get();
            item.setQuantity(item.getQuantity() + req.getQuantity());
        } else {
            CartItem newItem = new CartItem();
            newItem.setCart(cart);
            newItem.setProductId(req.getProductId());
            newItem.setProductName(req.getProductName());
            newItem.setUnitPrice(req.getUnitPrice());
            newItem.setQuantity(req.getQuantity());
            cart.getItems().add(newItem);
        }

        Cart saved = cartRepository.save(cart);
        log.info("[CART] addItem user={}, productId={}, qty={}",
                req.getUsername(), req.getProductId(), req.getQuantity());
        return toResponse(saved);
    }

    public CartResponse updateItem(String username, Long productId, UpdateItemRequest req) {
        Cart cart = cartRepository.findByUsernameWithItems(username)
                .orElseThrow(() -> new CartNotFoundException(username));

        CartItem item = cart.getItems().stream()
                .filter(i -> i.getProductId().equals(productId))
                .findFirst()
                .orElseThrow(() -> new CartItemNotFoundException(productId));

        item.setQuantity(req.getQuantity());
        Cart saved = cartRepository.save(cart);
        log.info("[CART] updateItem user={}, productId={}, newQty={}", username, productId, req.getQuantity());
        return toResponse(saved);
    }

    public CartResponse removeItem(String username, Long productId) {
        Cart cart = cartRepository.findByUsernameWithItems(username)
                .orElseThrow(() -> new CartNotFoundException(username));

        boolean removed = cart.getItems().removeIf(i -> i.getProductId().equals(productId));
        if (!removed) {
            throw new CartItemNotFoundException(productId);
        }
        Cart saved = cartRepository.save(cart);
        log.info("[CART] removeItem user={}, productId={}", username, productId);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public CartResponse getCart(String username) {
        Cart cart = cartRepository.findByUsernameWithItems(username)
                .orElseGet(() -> Cart.builder()
                        .username(username)
                        .items(new ArrayList<>())
                        .build());
        return toResponse(cart);
    }

    public void clearCart(String username) {
        Cart cart = cartRepository.findByUsernameWithItems(username)
                .orElseThrow(() -> new CartNotFoundException(username));
        cart.getItems().clear();
        cartRepository.save(cart);
        log.info("[CART] clear user={}", username);
    }

    /**
     * Checkout: cart'ı order-service'e gönder (saga başlatır), başarılıysa cart temizlenir.
     */
    public CheckoutResponse checkout(CheckoutRequest req) {
        Cart cart = cartRepository.findByUsernameWithItems(req.getUsername())
                .orElseThrow(() -> new CartNotFoundException(req.getUsername()));

        if (cart.getItems().isEmpty()) {
            throw new BusinessException("Cart is empty", HttpStatus.BAD_REQUEST);
        }

        Map<String, Object> orderReq = new HashMap<>();
        orderReq.put("username", req.getUsername());
        orderReq.put("cardNumber", req.getCardNumber());
        orderReq.put("cardHolder", req.getCardHolder());
        orderReq.put("expiryMonth", req.getExpiryMonth());
        orderReq.put("expiryYear", req.getExpiryYear());
        orderReq.put("cvc", req.getCvc());

        List<Map<String, Object>> items = cart.getItems().stream()
                .map(ci -> {
                    Map<String, Object> i = new HashMap<>();
                    i.put("productId", ci.getProductId());
                    i.put("productName", ci.getProductName());
                    i.put("quantity", ci.getQuantity());
                    i.put("unitPrice", ci.getUnitPrice());
                    return i;
                })
                .collect(Collectors.toList());
        orderReq.put("items", items);

        try {
            Map<String, Object> orderResp = orderClient.createOrder(orderReq);
            log.info("[CART] checkout success user={}, orderId={}", req.getUsername(), orderResp.get("id"));

            cart.getItems().clear();
            cartRepository.save(cart);

            CheckoutResponse resp = new CheckoutResponse();
            resp.setOrderId(orderResp.get("id") != null
                    ? Long.valueOf(orderResp.get("id").toString()) : null);
            resp.setOrderStatus(String.valueOf(orderResp.get("status")));
            resp.setTotalAmount(new BigDecimal(orderResp.get("totalAmount").toString()));
            resp.setMessage("Checkout completed. Saga akışı başladı, order durumunu takip edin.");
            return resp;
        } catch (Exception e) {
            log.error("[CART] checkout FAILED user={}: {}", req.getUsername(), e.getMessage());
            throw new BusinessException("Checkout failed: " + e.getMessage(), HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    private Cart createNewCart(String username) {
        Cart cart = Cart.builder()
                .username(username)
                .items(new ArrayList<>())
                .build();
        return cartRepository.save(cart);
    }

    private CartResponse toResponse(Cart cart) {
        List<CartItemResponse> itemDtos = cart.getItems().stream()
                .map(i -> {
                    CartItemResponse r = new CartItemResponse();
                    r.setId(i.getId());
                    r.setProductId(i.getProductId());
                    r.setProductName(i.getProductName());
                    r.setUnitPrice(i.getUnitPrice());
                    r.setQuantity(i.getQuantity());
                    r.setTotalPrice(i.getUnitPrice().multiply(BigDecimal.valueOf(i.getQuantity())));
                    return r;
                })
                .collect(Collectors.toList());

        BigDecimal grandTotal = itemDtos.stream()
                .map(CartItemResponse::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        int totalCount = itemDtos.stream().mapToInt(CartItemResponse::getQuantity).sum();

        CartResponse resp = new CartResponse();
        resp.setId(cart.getId());
        resp.setUsername(cart.getUsername());
        resp.setItems(itemDtos);
        resp.setGrandTotal(grandTotal);
        resp.setTotalItemCount(totalCount);
        resp.setUpdatedAt(cart.getUpdatedAt());
        return resp;
    }
}
