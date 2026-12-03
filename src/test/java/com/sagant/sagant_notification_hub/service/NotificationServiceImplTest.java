package com.sagant.sagant_notification_hub.service;

import com.sagant.sagant_notification_hub.config.RabbitConfig;
import com.sagant.sagant_notification_hub.models.NotificationRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class NotificationServiceImplTest {

    @Mock
    private RabbitTemplate rabbitTemplate;

    @InjectMocks
    private NotificationServiceImpl service;

    private NotificationRequest request() {
        NotificationRequest r = new NotificationRequest();
        ReflectionTestUtils.setField(r, "subject", "subj");
        return r;
    }

    @Test
    void processNotification_sendsToRabbit() {
        NotificationRequest r = request();
        service.processNotification(r);
        verify(rabbitTemplate).convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.ROUTING_KEY, r);
    }

    @Test
    void processNotification_generatesNotificationIdWhenMissing() {
        NotificationRequest r = request();
        service.processNotification(r);
        org.junit.jupiter.api.Assertions.assertNotNull(r.getNotificationId());
    }

    @Test
    void processNotification_keepsExistingNotificationId() {
        NotificationRequest r = request();
        r.setNotificationId("fixed");
        service.processNotification(r);
        org.junit.jupiter.api.Assertions.assertEquals("fixed", r.getNotificationId());
    }

    @Test
    void processNotification_rabbitFailure_propagates() {
        NotificationRequest r = request();
        doThrow(new AmqpException("down")).when(rabbitTemplate)
                .convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.ROUTING_KEY, r);
        assertThrows(AmqpException.class, () -> service.processNotification(r));
    }
}

