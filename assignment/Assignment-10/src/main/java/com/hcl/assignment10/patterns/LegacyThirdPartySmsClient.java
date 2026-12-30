package com.hcl.assignment10.patterns;

/**
 * Incompatible third-party SMS SDK whose method signature differs from NotificationSender.
 */
public class LegacyThirdPartySmsClient {

    private String lastDispatched;

    public void dispatchSmsPacket(String phoneOrHandle, String textPayload, int priorityCode) {
        this.lastDispatched = "SMS[" + priorityCode + "] -> " + phoneOrHandle + ": " + textPayload;
    }

    public String getLastDispatched() {
        return lastDispatched;
    }
}
