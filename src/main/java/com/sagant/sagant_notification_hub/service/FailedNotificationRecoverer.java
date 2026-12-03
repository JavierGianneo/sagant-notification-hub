package com.sagant.sagant_notification_hub.service;

import com.sagant.sagant_notification_hub.entity.FailedNotification;
import com.sagant.sagant_notification_hub.models.NotificationRequest;
import com.sagant.sagant_notification_hub.repository.FailedNotificationRepository;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.retry.MessageRecoverer;
import org.springframework.amqp.rabbit.support.ListenerExecutionFailedException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;

@Slf4j
@Component
public class FailedNotificationRecoverer implements MessageRecoverer {

    private static final int MAX_MESSAGE = 2000;
    private static final int MAX_STACK = 10000;

    private final FailedNotificationRepository repository;
    private final ObjectMapper objectMapper = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    private final int maxAttempts;

    public FailedNotificationRecoverer(FailedNotificationRepository repository,
                                       @Value("${spring.rabbitmq.listener.simple.retry.max-attempts:3}") int maxAttempts) {
        this.repository = repository;
        this.maxAttempts = maxAttempts;
    }

    @Override
    public void recover(Message message, Throwable cause) {
        try {
            repository.save(toEntity(message, cause));
        } catch (Exception e) {
            log.error("Could not persist failed notification", e);
            throw new AmqpRejectAndDontRequeueException("Persist failed", e);
        }
    }

    private FailedNotification toEntity(Message message, Throwable cause) {
        Throwable root = cause instanceof ListenerExecutionFailedException && cause.getCause() != null
                ? cause.getCause() : cause;

        FailedNotification failed = new FailedNotification();
        failed.setPayload(new String(message.getBody(), StandardCharsets.UTF_8));
        failed.setAttempts(maxAttempts);
        failed.setErrorClass(root.getClass().getName());
        failed.setErrorMessage(truncate(root.getMessage(), MAX_MESSAGE));
        failed.setStackTrace(truncate(stackTraceOf(root), MAX_STACK));

        try {
            NotificationRequest request = objectMapper.readValue(message.getBody(), NotificationRequest.class);
            failed.setNotificationId(request.getNotificationId());
            failed.setChannel(request.getChannel());
            failed.setRecipient(request.getRecipient());
            failed.setSubject(request.getSubject());
            failed.setPriority(request.getPriority());
        } catch (Exception e) {
            log.warn("Could not deserialize failed message, saving raw payload only", e);
        }
        return failed;
    }

    private static String stackTraceOf(Throwable t) {
        StringWriter sw = new StringWriter();
        t.printStackTrace(new PrintWriter(sw));
        return sw.toString();
    }

    private static String truncate(String value, int max) {
        if (value == null || value.length() <= max) {
            return value;
        }
        return value.substring(0, max);
    }
}
