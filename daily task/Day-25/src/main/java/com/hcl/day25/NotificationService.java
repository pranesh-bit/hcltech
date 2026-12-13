package com.hcl.day25;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

/**
 * Demonstrates constructor-only dependency injection combining @Primary and @Qualifier.
 */
@Service
public class NotificationService {

    private final NotificationSender primarySender;
    private final NotificationSender smsSender;

    public NotificationService(
            NotificationSender primarySender,
            @Qualifier("smsSender") NotificationSender smsSender
    ) {
        this.primarySender = primarySender;
        this.smsSender = smsSender;
    }

    public String notifyDefault(String recipient, String message) {
        return primarySender.send(recipient, message);
    }

    public String notifyUrgentSms(String phone, String message) {
        return smsSender.send(phone, message);
    }

    public String getPrimaryChannel() {
        return primarySender.channel();
    }

    public String getSmsChannel() {
        return smsSender.channel();
    }
}
