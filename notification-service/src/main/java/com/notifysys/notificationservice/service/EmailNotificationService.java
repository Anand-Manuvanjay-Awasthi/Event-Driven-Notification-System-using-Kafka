package com.notifysys.notificationservice.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class EmailNotificationService {

    /**
     * In a real project this would use JavaMailSender or something like SendGrid.
     * For now we just log it so we can see the flow working end to end.
     */
    public void sendEmail(String toEmail, String subject, String body) {
        log.info("========== [EMAIL NOTIFICATION] ==========");
        log.info("To      : {}", toEmail);
        log.info("Subject : {}", subject);
        log.info("Body    : {}", body);
        log.info("==========================================");
    }
}
