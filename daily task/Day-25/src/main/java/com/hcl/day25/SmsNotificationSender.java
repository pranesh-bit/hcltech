package com.hcl.day25;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;

@Component("smsSender")
public class SmsNotificationSender implements NotificationSender {

    @PostConstruct
    public void init() {
        System.out.println("[Lifecycle] @PostConstruct -> SmsNotificationSender ready");
    }

    @PreDestroy
    public void cleanup() {
        System.out.println("[Lifecycle] @PreDestroy -> SmsNotificationSender closed");
    }

    @Override
    public String channel() {
        return "SMS";
    }

    @Override
    public String send(String recipient, String message) {
        return "[SMS -> " + recipient + "] " + message;
    }
}
