package com.notifysys.orderservice.service;

import com.notifysys.orderservice.dto.OrderResponse;
import com.notifysys.orderservice.dto.PlaceOrderRequest;
import com.notifysys.orderservice.entity.Order;
import com.notifysys.orderservice.kafka.OrderEventProducer;
import com.notifysys.orderservice.kafka.OrderPlacedEvent;
import com.notifysys.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderEventProducer orderEventProducer;

    @Transactional
    public OrderResponse placeOrder(PlaceOrderRequest request) {
        log.info("Placing order for userId={}, product={}", request.getUserId(), request.getProductName());

        Order order = Order.builder()
                .userId(request.getUserId())
                .productName(request.getProductName())
                .quantity(request.getQuantity())
                .totalPrice(request.getTotalPrice())
                .build();

        Order savedOrder = orderRepository.save(order);
        log.info("Order saved with id={}", savedOrder.getId());

        // Publish event to Kafka
        OrderPlacedEvent event = OrderPlacedEvent.from(
                savedOrder.getId(),
                savedOrder.getUserId(),
                savedOrder.getProductName(),
                savedOrder.getQuantity(),
                savedOrder.getTotalPrice()
        );
        orderEventProducer.publishOrderPlacedEvent(event);

        return mapToResponse(savedOrder);
    }

    public List<OrderResponse> getOrdersByUser(Long userId) {
        return orderRepository.findByUserId(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private OrderResponse mapToResponse(Order order) {
        return OrderResponse.builder()
                .id(order.getId())
                .userId(order.getUserId())
                .productName(order.getProductName())
                .quantity(order.getQuantity())
                .totalPrice(order.getTotalPrice())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .build();
    }
}
