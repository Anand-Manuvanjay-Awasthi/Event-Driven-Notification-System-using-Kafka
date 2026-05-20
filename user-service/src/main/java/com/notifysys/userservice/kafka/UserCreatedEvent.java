package com.notifysys.userservice.kafka;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserCreatedEvent {

    // Unique ID for each event - used for idempotency on consumer side
    private String eventId;

    private Long userId;
    private String name;
    private String email;
    private String phone;
    private LocalDateTime timestamp;

    public static UserCreatedEvent from(Long userId, String name, String email, String phone) {
        return UserCreatedEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .userId(userId)
                .name(name)
                .email(email)
                .phone(phone)
                .timestamp(LocalDateTime.now())
                .build();
    }
}
