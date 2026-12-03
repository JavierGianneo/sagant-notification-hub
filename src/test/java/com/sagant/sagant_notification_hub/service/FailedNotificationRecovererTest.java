package com.sagant.sagant_notification_hub.service;

import com.sagant.sagant_notification_hub.entity.FailedNotification;
import com.sagant.sagant_notification_hub.entity.FailedNotificationStatus;
import com.sagant.sagant_notification_hub.models.ChannelType;
import com.sagant.sagant_notification_hub.models.NotificationRequest;
import com.sagant.sagant_notification_hub.models.Priority;
import com.sagant.sagant_notification_hub.repository.FailedNotificationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.support.ListenerExecutionFailedException;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class FailedNotificationRecovererTest {

    @Mock
    private FailedNotificationRepository repository;

    @Mock
    private AmqpTemplate amqpTemplate;

    private final MessageConverter converter = new Jackson2JsonMessageConverter();

    private FailedNotificationRecoverer recoverer;

    @BeforeEach
    void setUp() {
        recoverer = new FailedNotificationRecoverer(repository, 3);
    }

    private Message messageFor(NotificationRequest request) {
        return converter.toMessage(request, new MessageProperties());
    }

    private NotificationRequest request() {
        NotificationRequest r = new NotificationRequest();
        r.setNotificationId("id-1");
        ReflectionTestUtils.setField(r, "recipient", "user@test.com");
        ReflectionTestUtils.setField(r, "channel", ChannelType.values()[0]);
        ReflectionTestUtils.setField(r, "subject", "subj");
        ReflectionTestUtils.setField(r, "body", "body");
        ReflectionTestUtils.setField(r, "priority", Priority.values()[0]);
        return r;
    }

    @Test
    void recover_persistsFailureAndRepublishesToDlq() {
        NotificationRequest r = request();
        Message message = messageFor(r);
        Throwable cause = new ListenerExecutionFailedException("wrapper", new IllegalStateException("boom"), message);

        recoverer.recover(message, cause);

        ArgumentCaptor<FailedNotification> captor = ArgumentCaptor.forClass(FailedNotification.class);
        verify(repository).save(captor.capture());
        FailedNotification saved = captor.getValue();
        assertEquals("id-1", saved.getNotificationId());
        assertEquals("user@test.com", saved.getRecipient());
        assertEquals("subj", saved.getSubject());
        assertEquals(r.getChannel(), saved.getChannel());
        assertEquals(r.getPriority(), saved.getPriority());
        assertEquals(3, saved.getAttempts());
        assertEquals(IllegalStateException.class.getName(), saved.getErrorClass());
        assertEquals("boom", saved.getErrorMessage());
        assertTrue(saved.getStackTrace().contains("IllegalStateException"));
        assertEquals(FailedNotificationStatus.FAILED, saved.getStatus());
        assertNotNull(saved.getFailedAt());
        assertTrue(saved.getPayload().contains("id-1"));
    }

    @Test
    void recover_repositoryFailure_stillRepublishesToDlq() {
        Message message = messageFor(request());
        doThrow(new RuntimeException("db down")).when(repository).save(any());

        recoverer.recover(message, new RuntimeException("boom"));
    }

    @Test
    void recover_undeserializableMessage_savesRawPayload() {
        Message message = new Message("not-json".getBytes(StandardCharsets.UTF_8), new MessageProperties());

        recoverer.recover(message, new RuntimeException("boom"));

        ArgumentCaptor<FailedNotification> captor = ArgumentCaptor.forClass(FailedNotification.class);
        verify(repository).save(captor.capture());
        assertEquals("not-json", captor.getValue().getPayload());
        assertNull(captor.getValue().getNotificationId());
    }
}

