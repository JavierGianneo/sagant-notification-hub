package com.sagant.sagant_notification_hub.service;

import com.sagant.sagant_notification_hub.config.RabbitConfig;
import com.sagant.sagant_notification_hub.models.NotificationRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final RabbitTemplate rabbitTemplate;

    @Override
    public void processNotification(NotificationRequest request) {
        if (request.getNotificationId() == null) {
            request.setNotificationId(UUID.randomUUID().toString());
        }
        log.info("Enqueuing notification {} with subject {}", request.getNotificationId(), request.getSubject());
        rabbitTemplate.convertAndSend(
                RabbitConfig.EXCHANGE, RabbitConfig.ROUTING_KEY, request);
    }
}
