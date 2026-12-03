package com.sagant.sagant_notification_hub.entity;

import com.sagant.sagant_notification_hub.models.ChannelType;
import com.sagant.sagant_notification_hub.models.Priority;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "failed_notifications")
public class FailedNotification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "notification_id")
    private String notificationId;

    @Enumerated(EnumType.STRING)
    private ChannelType channel;

    private String recipient;

    private String subject;

    @Enumerated(EnumType.STRING)
    private Priority priority;

    @Column(columnDefinition = "text")
    private String payload;

    private int attempts;

    @Column(name = "error_class")
    private String errorClass;

    @Column(name = "error_message", length = 2000)
    private String errorMessage;

    @Column(name = "stack_trace", columnDefinition = "text")
    private String stackTrace;

    @Enumerated(EnumType.STRING)
    private FailedNotificationStatus status = FailedNotificationStatus.FAILED;

    @Column(name = "failed_at")
    private Instant failedAt = Instant.now();
}

