package com.notifysys.notificationservice.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.notifysys.notificationservice.dto.UserCreatedEvent;
import com.notifysys.notificationservice.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserCreatedEventConsumer {

    private final NotificationService notificationService;
    private final ObjectMapper objectMapper;

    @KafkaListener(
            topics = "${kafka.topics.user-created}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void handleUserCreatedEvent(
            @Payload Object payload,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset
    ) {
        log.info("Received message from topic={}, partition={}, offset={}", topic, partition, offset);

        // Deserialize from LinkedHashMap (JsonDeserializer with Object.class gives us this)
        UserCreatedEvent event = objectMapper.convertValue(payload, UserCreatedEvent.class);

        log.info("Processing UserCreatedEvent - eventId={}, userId={}, email={}",
                event.getEventId(), event.getUserId(), event.getEmail());

        // Idempotency check — skip if we already handled this event
        if (notificationService.isAlreadyProcessed(event.getEventId())) {
            log.warn("Duplicate event detected, skipping. eventId={}", event.getEventId());
            return;
        }

        notificationService.sendUserRegistrationNotifications(
                event.getUserId(),
                event.getName(),
                event.getEmail(),
                event.getPhone()
        );

        notificationService.markEventAsProcessed(event.getEventId(), "USER_CREATED");

        log.info("UserCreatedEvent processed successfully. eventId={}", event.getEventId());
    }

    // Listens on the Dead Letter Topic for this event type
    @KafkaListener(
            topics = "${kafka.topics.user-created-dlt}",
            groupId = "${spring.kafka.consumer.group-id}-dlt"
    )
    public void handleUserCreatedDlt(@Payload Object payload) {
        log.error("========== [DEAD LETTER TOPIC] ==========");
        log.error("UserCreatedEvent failed after all retries: {}", payload);
        log.error("=========================================");
        // In a real system you'd persist this or alert someone
    }
}
