package com.sagant.sagant_notification_hub.service;

import com.sagant.sagant_notification_hub.models.NotificationRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class NotificationServiceImpl implements NotificationService {

    public void processNotification(NotificationRequest request) {
        log.info("Notification is being processing with subject {}", request.getSubject());
    }
}
