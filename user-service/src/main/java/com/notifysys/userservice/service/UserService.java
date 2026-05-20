package com.notifysys.userservice.service;

import com.notifysys.userservice.dto.RegisterUserRequest;
import com.notifysys.userservice.dto.UserResponse;
import com.notifysys.userservice.entity.User;
import com.notifysys.userservice.exception.UserAlreadyExistsException;
import com.notifysys.userservice.kafka.UserCreatedEvent;
import com.notifysys.userservice.kafka.UserEventProducer;
import com.notifysys.userservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserEventProducer userEventProducer;

    @Transactional
    public UserResponse registerUser(RegisterUserRequest request) {
        log.info("Registering new user with email={}", request.getEmail());

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new UserAlreadyExistsException("User with email " + request.getEmail() + " already exists");
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .build();

        User savedUser = userRepository.save(user);
        log.info("User saved with id={}", savedUser.getId());

        // Publish event to Kafka after saving user
        UserCreatedEvent event = UserCreatedEvent.from(
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
                savedUser.getPhone()
        );
        userEventProducer.publishUserCreatedEvent(event);

        return mapToResponse(savedUser);
    }

    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private UserResponse mapToResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
