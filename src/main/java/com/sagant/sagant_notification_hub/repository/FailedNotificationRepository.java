package com.sagant.sagant_notification_hub.repository;

import com.sagant.sagant_notification_hub.entity.FailedNotification;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FailedNotificationRepository extends JpaRepository<FailedNotification, Long> {
}

