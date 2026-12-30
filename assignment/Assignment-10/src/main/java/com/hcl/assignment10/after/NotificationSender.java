package com.hcl.assignment10.after;

/**
 * Notification abstraction allowing interchangeable delivery channels (Email, SMS adapter, mock).
 */
public interface NotificationSender {
    void send(String recipient, String message);
}
