package com.notifysys.notificationservice.service;

import com.notifysys.notificationservice.entity.Notification;
import com.notifysys.notificationservice.entity.ProcessedEvent;
import com.notifysys.notificationservice.repository.NotificationRepository;
import com.notifysys.notificationservice.repository.ProcessedEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final ProcessedEventRepository processedEventRepository;
    private final EmailNotificationService emailService;
    private final SmsNotificationService smsService;

    /**
     * Check if this event was already processed — prevents duplicate notifications
     * if Kafka delivers the same message more than once.
     */
    public boolean isAlreadyProcessed(String eventId) {
        return processedEventRepository.existsByEventId(eventId);
    }

    @Transactional
    public void markEventAsProcessed(String eventId, String eventType) {
        ProcessedEvent processedEvent = ProcessedEvent.builder()
                .eventId(eventId)
                .eventType(eventType)
                .build();
        processedEventRepository.save(processedEvent);
        log.debug("Marked eventId={} as processed", eventId);
    }

    @Transactional
    public void sendUserRegistrationNotifications(Long userId, String name, String email, String phone) {
        String message = "Welcome to NotifySys, " + name + "! Your account has been created.";

        // Mock email
        emailService.sendEmail(email, "Welcome to NotifySys!", message);

        // Mock SMS
        if (phone != null && !phone.isBlank()) {
            smsService.sendSms(phone, message);
        }

        // Save in-app notification in DB
        saveInAppNotification(userId, "USER_CREATED", message);

        log.info("All notifications sent for new user userId={}", userId);
    }

    @Transactional
    public void sendOrderNotifications(Long userId, Long orderId, String productName,
                                       Integer quantity, String userEmail) {
        String message = String.format(
                "Your order #%d for %d x %s has been placed successfully!", orderId, quantity, productName
        );

        // Mock email
        emailService.sendEmail(userEmail, "Order Confirmation #" + orderId, message);

        // Mock SMS — we don't have phone here, so just log
        smsService.sendSms("N/A", "Order #" + orderId + " placed for " + productName);

        // Save in-app notification in DB
        saveInAppNotification(userId, "ORDER_PLACED", message);

        log.info("All notifications sent for orderId={}, userId={}", orderId, userId);
    }

    private void saveInAppNotification(Long userId, String eventType, String message) {
        Notification notification = Notification.builder()
                .userId(userId)
                .type("IN_APP")
                .eventType(eventType)
                .message(message)
                .status("SENT")
                .build();
        notificationRepository.save(notification);
        log.debug("In-app notification saved for userId={}, eventType={}", userId, eventType);
    }

    public List<Notification> getNotificationsForUser(Long userId) {
        return notificationRepository.findByUserId(userId);
    }
}
