package com.sagant.sagant_notification_hub.integration;

import com.sagant.sagant_notification_hub.entity.FailedNotification;
import com.sagant.sagant_notification_hub.models.ChannelType;
import com.sagant.sagant_notification_hub.models.NotificationRequest;
import com.sagant.sagant_notification_hub.repository.FailedNotificationRepository;
import com.sagant.sagant_notification_hub.service.channel.LogNotificationChannel;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatcher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Duration;
import java.util.List;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class NotificationIntegrationTest {

    private static final String API_KEY = "test-api-key";
    private static final String URL = "/api/v1/notifications";

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16");

    @Container
    @ServiceConnection
    static RabbitMQContainer rabbit = new RabbitMQContainer("rabbitmq:3-management");

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry registry) {
        registry.add("app.security.api-key", () -> API_KEY);
        registry.add("spring.rabbitmq.listener.simple.retry.initial-interval", () -> "100");
        registry.add("spring.rabbitmq.listener.simple.retry.multiplier", () -> "1");
    }

    @Autowired
    TestRestTemplate restTemplate;

    @Autowired
    FailedNotificationRepository failedRepository;

    @MockitoSpyBean
    LogNotificationChannel logChannel;

    private static final String BODY = """
            {
              "recipient": "user@mail.com",
              "channel": "LOG",
              "subject": "Test",
              "body": "Prueba de integracion",
              "priority": "MEDIUM"
            }
            """;

    @Test
    void shouldAcceptNotificationWithValidApiKey() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-API-Key", API_KEY);

        ResponseEntity<String> response =
                restTemplate.postForEntity(URL, new HttpEntity<>(BODY, headers), String.class);

        assertTrue(response.getStatusCode().is2xxSuccessful());
    }

    @Test
    void shouldRejectRequestWithoutApiKey() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        ResponseEntity<String> response =
                restTemplate.postForEntity(URL, new HttpEntity<>(BODY, headers), String.class);

        assertTrue(response.getStatusCode() == HttpStatus.UNAUTHORIZED
                || response.getStatusCode() == HttpStatus.FORBIDDEN);
    }

    @Test
    void shouldRejectInvalidPayload() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-API-Key", API_KEY);

        ResponseEntity<String> response =
                restTemplate.postForEntity(URL, new HttpEntity<>("{}", headers), String.class);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void shouldRetryAndPersistFailedNotificationWhenChannelKeepsFailing() {
        // Subject único: evita mezclar mensajes de otros tests procesados en async
        String subject = "retry-test";
        ArgumentMatcher<NotificationRequest> mine = r -> r != null && subject.equals(r.getSubject());
        doThrow(new IllegalStateException("boom")).when(logChannel).send(argThat(mine));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-API-Key", API_KEY);

        String body = BODY.replace("\"Test\"", "\"" + subject + "\"");
        ResponseEntity<String> response =
                restTemplate.postForEntity(URL, new HttpEntity<>(body, headers), String.class);
        assertTrue(response.getStatusCode().is2xxSuccessful());

        await().atMost(Duration.ofSeconds(20)).untilAsserted(() ->
                assertEquals(1, failedRepository.findAll().stream()
                        .filter(f -> subject.equals(f.getSubject())).count()));

        verify(logChannel, times(3)).send(argThat(mine));

        List<FailedNotification> saved = failedRepository.findAll().stream()
                .filter(f -> subject.equals(f.getSubject())).toList();
        FailedNotification failed = saved.get(0);
        assertEquals(ChannelType.LOG, failed.getChannel());
        assertEquals("user@mail.com", failed.getRecipient());
        assertEquals(3, failed.getAttempts());
        assertEquals("boom", failed.getErrorMessage());
    }
}
