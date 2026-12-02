package com.sagant.sagant_notification_hub.service;

import com.sagant.sagant_notification_hub.models.NotificationRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class NotificationConsumerTest {

    @Mock
    private NotificationDispatcher dispatcher;

    @InjectMocks
    private NotificationConsumer consumer;

    private NotificationRequest request() {
        NotificationRequest r = new NotificationRequest();
        ReflectionTestUtils.setField(r, "subject", "subj");
        return r;
    }

    @Test
    void consume_delegatesToDispatcher() {
        NotificationRequest r = request();
        consumer.consume(r);
        verify(dispatcher).dispatch(r);
    }

    @Test
    void consume_dispatcherFailure_propagatesForDeadLetter() {
        NotificationRequest r = request();
        RuntimeException ex = new RuntimeException("boom");
        doThrow(ex).when(dispatcher).dispatch(r);

        RuntimeException thrown = assertThrows(RuntimeException.class, () -> consumer.consume(r));
        assertSame(ex, thrown);
    }
}

