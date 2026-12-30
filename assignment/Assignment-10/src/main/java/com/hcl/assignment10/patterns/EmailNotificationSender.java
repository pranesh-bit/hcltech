package com.hcl.assignment10.patterns;

import com.hcl.assignment10.after.NotificationSender;

public class EmailNotificationSender implements NotificationSender {

    private String lastSentLog;

    @Override
    public void send(String recipient, String message) {
        this.lastSentLog = "EMAIL to=" + recipient + " msg=" + message;
    }

    public String getLastSentLog() {
        return lastSentLog;
    }
}
