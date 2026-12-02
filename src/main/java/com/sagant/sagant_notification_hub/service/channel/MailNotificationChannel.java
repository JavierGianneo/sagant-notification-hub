package com.sagant.sagant_notification_hub.service.channel;

import com.sagant.sagant_notification_hub.models.ChannelType;
import com.sagant.sagant_notification_hub.models.NotificationRequest;
import com.sagant.sagant_notification_hub.service.NotificationChannel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class MailNotificationChannel implements NotificationChannel {

    private final JavaMailSender mailSender;
    private final String from;

    public MailNotificationChannel(JavaMailSender mailSender,
                                   @Value("${app.notification.mail.from}") String from) {
        this.mailSender = mailSender;
        this.from = from;
    }

    @Override
    public ChannelType getType() {
        return ChannelType.MAIL;
    }

    @Override
    public void send(NotificationRequest request) {
        log.info("Sending mail notification to {}", request.getRecipient());
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(request.getRecipient());
        message.setSubject(request.getSubject());
        message.setText(request.getBody());
        try {
            mailSender.send(message);
        } catch (MailException e) {
            throw new IllegalStateException("Failed to send mail to " + request.getRecipient(), e);
        }
    }
}

