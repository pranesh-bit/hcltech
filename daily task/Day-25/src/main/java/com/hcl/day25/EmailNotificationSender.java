package com.hcl.day25;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

@Component("emailSender")
@Primary
public class EmailNotificationSender implements NotificationSender {

    private boolean initialized;
    private boolean destroyed;

    @PostConstruct
    public void init() {
        this.initialized = true;
        System.out.println("[Lifecycle] @PostConstruct -> EmailNotificationSender ready");
    }

    @PreDestroy
    public void cleanup() {
        this.destroyed = true;
        System.out.println("[Lifecycle] @PreDestroy -> EmailNotificationSender closed");
    }

    @Override
    public String channel() {
        return "EMAIL";
    }

    @Override
    public String send(String recipient, String message) {
        return "[EMAIL -> " + recipient + "] " + message;
    }

    public boolean isInitialized() {
        return initialized;
    }

    public boolean isDestroyed() {
        return destroyed;
    }
}
