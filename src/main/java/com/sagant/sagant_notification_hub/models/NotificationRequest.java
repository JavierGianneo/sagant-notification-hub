package com.sagant.sagant_notification_hub.models;

import lombok.Getter;

import java.util.Map;

@Getter
public class NotificationRequest {
    private String recipient;
    private Channel channel;
    private String subject;
    private String body;
    private Priority priority;
    private Map<String, String> metadata;
}
