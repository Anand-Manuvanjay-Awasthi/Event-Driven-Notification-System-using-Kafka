package com.notifysys.notificationservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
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
}
