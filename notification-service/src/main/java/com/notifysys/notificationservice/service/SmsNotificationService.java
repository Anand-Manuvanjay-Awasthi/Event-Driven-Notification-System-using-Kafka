package com.notifysys.notificationservice.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class SmsNotificationService {

    /**
     * In a real project this would call Twilio or some SMS gateway.
     * Mocked here for demo purposes.
     */
    public void sendSms(String toPhone, String message) {
        log.info("========== [SMS NOTIFICATION] ==========");
        log.info("To      : {}", toPhone);
        log.info("Message : {}", message);
        log.info("========================================");
    }
}
