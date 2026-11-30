package com.sagant.sagant_notification_hub.service;


import com.sagant.sagant_notification_hub.models.NotificationRequest;

public interface NotificationService {
    void processNotification(NotificationRequest request);
}
