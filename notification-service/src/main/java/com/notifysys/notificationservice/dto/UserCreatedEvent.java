package com.notifysys.notificationservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserCreatedEvent {

    private String eventId;
    private Long userId;
    private String name;
    private String email;
    private String phone;
    private LocalDateTime timestamp;
}
