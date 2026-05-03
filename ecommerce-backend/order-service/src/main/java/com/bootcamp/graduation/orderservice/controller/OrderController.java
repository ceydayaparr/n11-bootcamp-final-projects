package com.bootcamp.graduation.orderservice.controller;

import com.bootcamp.graduation.orderservice.dto.CreateOrderRequest;
import com.bootcamp.graduation.orderservice.dto.OrderResponse;
import com.bootcamp.graduation.orderservice.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Tag(name = "Orders", description = "Order management with Saga pattern")
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Create new order",
            description = "Initiates saga: order CREATED -> stock reserve (RabbitMQ) -> payment (Feign) -> COMPLETED. " +
                    "On payment failure: compensation (stock release). " +
                    "Mock card rule: last digit 4 = FAIL, others = SUCCESS."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Order created (status=CREATED, saga continues async)"),
            @ApiResponse(responseCode = "400", description = "Invalid request body")
    })
    public OrderResponse create(@Valid @RequestBody CreateOrderRequest req) {
        return orderService.createOrder(req);
    }

    @GetMapping
    @Operation(
            summary = "List orders",
            description = "Returns all orders. Filter by username query param for user-specific orders."
    )
    public List<OrderResponse> findAll(@RequestParam(required = false) String username) {
        if (username != null && !username.isBlank()) {
            return orderService.findByUsername(username);
        }
        return orderService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Get order by ID",
            description = "Returns order with current saga status. " +
                    "Possible values: CREATED, STOCK_RESERVED, PAID, COMPLETED, STOCK_REJECTED, PAYMENT_FAILED, CANCELLED. " +
                    "Call ~5s after creation to see final saga status."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Order found"),
            @ApiResponse(responseCode = "404", description = "Order not found")
    })
    public OrderResponse findById(@PathVariable Long id) {
        return orderService.findById(id);
    }
}
