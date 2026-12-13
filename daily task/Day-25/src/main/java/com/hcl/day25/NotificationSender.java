package com.hcl.day25;

public interface NotificationSender {

    String channel();

    String send(String recipient, String message);
}
