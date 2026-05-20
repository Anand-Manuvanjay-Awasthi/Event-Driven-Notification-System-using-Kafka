package com.notifysys.orderservice.kafka;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderPlacedEvent {

    private String eventId;

    private Long orderId;
    private Long userId;
    private String productName;
    private Integer quantity;
    private BigDecimal totalPrice;
    private LocalDateTime timestamp;

    public static OrderPlacedEvent from(Long orderId, Long userId, String productName,
                                        Integer quantity, BigDecimal totalPrice) {
        return OrderPlacedEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .orderId(orderId)
                .userId(userId)
                .productName(productName)
                .quantity(quantity)
                .totalPrice(totalPrice)
                .timestamp(LocalDateTime.now())
                .build();
    }
}
