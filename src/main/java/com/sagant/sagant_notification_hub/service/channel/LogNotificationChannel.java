package com.sagant.sagant_notification_hub.service.channel;

import com.sagant.sagant_notification_hub.models.ChannelType;
import com.sagant.sagant_notification_hub.models.NotificationRequest;
import com.sagant.sagant_notification_hub.service.NotificationChannel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class LogNotificationChannel implements NotificationChannel {

    @Override
    public ChannelType getType() {
        return ChannelType.LOG;
    }

    @Override
    public void send(NotificationRequest request) {
        log.info("[LOG NOTIFICATION] recipient={} subject={} priority={} body={}",
                request.getRecipient(), request.getSubject(), request.getPriority(), request.getBody());
    }
}

