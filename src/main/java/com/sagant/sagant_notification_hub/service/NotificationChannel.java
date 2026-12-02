package com.sagant.sagant_notification_hub.service;

import com.sagant.sagant_notification_hub.models.ChannelType;
import com.sagant.sagant_notification_hub.models.NotificationRequest;

public interface NotificationChannel {
    ChannelType getType();
    void send(NotificationRequest request);
}