package com.bootcamp.graduation.orderservice.service;

import com.bootcamp.graduation.orderservice.entity.Order;
import com.bootcamp.graduation.orderservice.entity.OrderStatus;
import com.bootcamp.graduation.orderservice.exception.OrderNotFoundException;
import com.bootcamp.graduation.orderservice.repository.OrderRepository;
import com.bootcamp.graduation.orderservice.saga.PaymentCardStore;
import com.bootcamp.graduation.orderservice.service.impl.OrderServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("OrderService Unit Tests")
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private RabbitTemplate rabbitTemplate;

    @Mock
    private PaymentCardStore cardStore;

    @InjectMocks
    private OrderServiceImpl orderService;

    private Order sampleOrder;

    @BeforeEach
    void setUp() {
        sampleOrder = Order.builder()
                .id(1L)
                .username("testuser")
                .totalAmount(new BigDecimal("299.00"))
                .status(OrderStatus.CREATED)
                .build();
    }

    @Test
    @DisplayName("findById returns order when exists")
    void findById_whenOrderExists_returnsResponse() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(sampleOrder));

        var result = orderService.findById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getUsername()).isEqualTo("testuser");
        assertThat(result.getStatus()).isEqualTo(OrderStatus.CREATED);
        verify(orderRepository).findById(1L);
    }

    @Test
    @DisplayName("findById throws OrderNotFoundException when order not found")
    void findById_whenOrderNotExists_throwsException() {
        when(orderRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.findById(99L))
                .isInstanceOf(OrderNotFoundException.class);
    }

    @Test
    @DisplayName("OrderStatus enum contains all saga states")
    void orderStatus_containsAllSagaStates() {
        assertThat(OrderStatus.values()).contains(
                OrderStatus.CREATED,
                OrderStatus.STOCK_RESERVED,
                OrderStatus.PAID,
                OrderStatus.COMPLETED,
                OrderStatus.STOCK_REJECTED,
                OrderStatus.PAYMENT_FAILED,
                OrderStatus.CANCELLED
        );
    }
}
