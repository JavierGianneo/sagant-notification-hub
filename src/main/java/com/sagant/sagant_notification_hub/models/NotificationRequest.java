package com.sagant.sagant_notification_hub.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;

@Getter
public class NotificationRequest {
    @Setter
    private String notificationId;
    @NotBlank(message = "Recipient is mandatory")
    @Size(max = 100)
    private String recipient;
    @NotNull(message = "ChannelType cannot be null")
    private ChannelType channel;
    @NotBlank(message = "Subject is mandatory")
    @Size(max = 50)
    private String subject;
    @NotBlank(message = "Body cannot be blank")
    private String body;
    @NotNull(message = "Priority cannot be null")
    private Priority priority;
    private Map<String, String> metadata;
}
