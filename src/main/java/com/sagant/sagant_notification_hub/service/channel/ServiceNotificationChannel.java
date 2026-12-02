package com.sagant.sagant_notification_hub.service.channel;

import com.sagant.sagant_notification_hub.models.ChannelType;
import com.sagant.sagant_notification_hub.models.NotificationRequest;
import com.sagant.sagant_notification_hub.service.NotificationChannel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Slf4j
@Component
public class ServiceNotificationChannel implements NotificationChannel {

    private final RestClient restClient;
    private final String url;

    public ServiceNotificationChannel(
            @Value("${app.notification.service.url}") String url,
            @Value("${app.notification.service.timeout-ms:3000}") int timeoutMs) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(timeoutMs);
        factory.setReadTimeout(timeoutMs);
        this.restClient = RestClient.builder().requestFactory(factory).build();
        this.url = url;
    }

    @Override
    public ChannelType getType() {
        return ChannelType.SERVICE;
    }

    @Override
    public void send(NotificationRequest request) {
        log.info("Sending notification to service endpoint: {}", url);
        restClient.post()
                .uri(url)
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .toBodilessEntity();
    }
}

