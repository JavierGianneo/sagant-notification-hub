package com.sagant.sagant_notification_hub.service;

import com.sagant.sagant_notification_hub.config.RabbitConfig;
import com.sagant.sagant_notification_hub.models.NotificationRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationConsumer {

    private final NotificationDispatcher dispatcher;

    @RabbitListener(queues = RabbitConfig.QUEUE)
    public void consume(NotificationRequest request) {
        MDC.put("notificationId", String.valueOf(request.getNotificationId()));
        try {
            log.info("Dispatching notification with subject {}", request.getSubject());
            dispatcher.dispatch(request);
        } finally {
            MDC.remove("notificationId");
        }
    }
}