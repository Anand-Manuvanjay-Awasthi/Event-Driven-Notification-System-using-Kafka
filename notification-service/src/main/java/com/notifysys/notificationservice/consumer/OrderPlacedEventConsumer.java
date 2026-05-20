package com.notifysys.notificationservice.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.notifysys.notificationservice.dto.OrderPlacedEvent;
import com.notifysys.notificationservice.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderPlacedEventConsumer {

    private final NotificationService notificationService;
    private final ObjectMapper objectMapper;

    @KafkaListener(
            topics = "${kafka.topics.order-placed}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void handleOrderPlacedEvent(
            @Payload Object payload,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset
    ) {
        log.info("Received message from topic={}, partition={}, offset={}", topic, partition, offset);

        OrderPlacedEvent event = objectMapper.convertValue(payload, OrderPlacedEvent.class);

        log.info("Processing OrderPlacedEvent - eventId={}, orderId={}, userId={}",
                event.getEventId(), event.getOrderId(), event.getUserId());

        // Idempotency check
        if (notificationService.isAlreadyProcessed(event.getEventId())) {
            log.warn("Duplicate event detected, skipping. eventId={}", event.getEventId());
            return;
        }

        // We don't have email in the order event, so we use a placeholder.
        // In a real system you'd either include it in the event or call User Service.
        String userEmail = "user-" + event.getUserId() + "@example.com";

        notificationService.sendOrderNotifications(
                event.getUserId(),
                event.getOrderId(),
                event.getProductName(),
                event.getQuantity(),
                userEmail
        );

        notificationService.markEventAsProcessed(event.getEventId(), "ORDER_PLACED");

        log.info("OrderPlacedEvent processed successfully. eventId={}", event.getEventId());
    }

    // Dead Letter Topic listener for order events
    @KafkaListener(
            topics = "${kafka.topics.order-placed-dlt}",
            groupId = "${spring.kafka.consumer.group-id}-dlt"
    )
    public void handleOrderPlacedDlt(@Payload Object payload) {
        log.error("========== [DEAD LETTER TOPIC] ==========");
        log.error("OrderPlacedEvent failed after all retries: {}", payload);
        log.error("=========================================");
    }
}
