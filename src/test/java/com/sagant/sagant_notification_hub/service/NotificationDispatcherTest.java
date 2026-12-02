package com.sagant.sagant_notification_hub.service;

import com.sagant.sagant_notification_hub.models.ChannelType;
import com.sagant.sagant_notification_hub.models.NotificationRequest;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class NotificationDispatcherTest {

    private NotificationRequest request(ChannelType channel) {
        NotificationRequest r = new NotificationRequest();
        ReflectionTestUtils.setField(r, "channel", channel);
        return r;
    }

    private NotificationChannel channel(ChannelType type) {
        NotificationChannel c = mock(NotificationChannel.class);
        when(c.getType()).thenReturn(type);
        return c;
    }

    @Test
    void dispatch_usesMatchingChannelOnly() {
        NotificationChannel log = channel(ChannelType.LOG);
        NotificationChannel mail = channel(ChannelType.MAIL);
        NotificationDispatcher dispatcher = new NotificationDispatcher(List.of(log, mail));
        NotificationRequest r = request(ChannelType.MAIL);

        dispatcher.dispatch(r);

        verify(mail).send(r);
        verify(log, never()).send(any());
    }

    @Test
    void dispatch_unsupportedChannel_throws() {
        NotificationDispatcher dispatcher = new NotificationDispatcher(List.of(channel(ChannelType.LOG)));
        NotificationRequest r = request(ChannelType.MAIL);

        assertThrows(IllegalArgumentException.class, () -> dispatcher.dispatch(r));
    }

    @Test
    void dispatch_nullChannel_throws() {
        NotificationDispatcher dispatcher = new NotificationDispatcher(List.of(channel(ChannelType.LOG)));

        assertThrows(IllegalArgumentException.class, () -> dispatcher.dispatch(request(null)));
    }

    @Test
    void dispatch_channelFailure_propagates() {
        NotificationChannel mail = channel(ChannelType.MAIL);
        NotificationRequest r = request(ChannelType.MAIL);
        doThrow(new RuntimeException("boom")).when(mail).send(r);
        NotificationDispatcher dispatcher = new NotificationDispatcher(List.of(mail));

        assertThrows(RuntimeException.class, () -> dispatcher.dispatch(r));
    }

    @Test
    void constructor_duplicateChannelTypes_throws() {
        List<NotificationChannel> channels = List.of(channel(ChannelType.LOG), channel(ChannelType.LOG));

        assertThrows(IllegalStateException.class, () -> new NotificationDispatcher(channels));
    }
}

