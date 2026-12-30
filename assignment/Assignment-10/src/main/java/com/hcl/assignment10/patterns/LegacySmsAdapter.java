package com.hcl.assignment10.patterns;

import com.hcl.assignment10.after.NotificationSender;

/**
 * Adapter Pattern: bridges LegacyThirdPartySmsClient to the domain NotificationSender interface.
 */
public class LegacySmsAdapter implements NotificationSender {

    private static final int DEFAULT_PRIORITY = 1;
    private final LegacyThirdPartySmsClient legacyClient;

    public LegacySmsAdapter(LegacyThirdPartySmsClient legacyClient) {
        this.legacyClient = legacyClient;
    }

    @Override
    public void send(String recipient, String message) {
        legacyClient.dispatchSmsPacket(recipient, message, DEFAULT_PRIORITY);
    }
}
