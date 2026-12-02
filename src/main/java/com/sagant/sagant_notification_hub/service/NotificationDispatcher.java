package com.sagant.sagant_notification_hub.service;

import com.sagant.sagant_notification_hub.models.ChannelType;
import com.sagant.sagant_notification_hub.models.NotificationRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Component
public class NotificationDispatcher {

    private final Map<ChannelType, NotificationChannel> channels;

    public NotificationDispatcher(List<NotificationChannel> channelList) {
        this.channels = channelList.stream()
                .collect(Collectors.toMap(NotificationChannel::getType, Function.identity()));
        log.info("Notification dispatcher initialized with channels: {}", channels.keySet());
    }

    public void dispatch(NotificationRequest request) {
        log.debug("Dispatching notification to channel {}", request.getChannel());
        NotificationChannel channel = channels.get(request.getChannel());
        if (channel == null) {
            log.error("Unsupported channel: {}. Available channels: {}", request.getChannel(), channels.keySet());
            throw new IllegalArgumentException("Unsupported channel: " + request.getChannel());
        }
        try {
            channel.send(request);
            log.info("Notification sent successfully through channel {}", request.getChannel());
        } catch (Exception e) {
            log.error("Failed to send notification through channel {}: {}", request.getChannel(), e.getMessage(), e);
            throw e;
        }
    }
}
