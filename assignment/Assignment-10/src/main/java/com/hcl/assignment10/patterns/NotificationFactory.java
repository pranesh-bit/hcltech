package com.hcl.assignment10.patterns;

import com.hcl.assignment10.after.NotificationSender;

/**
 * Factory Pattern: centralizes channel-to-NotificationSender instantiation.
 */
public final class NotificationFactory {

    public enum Channel { EMAIL, SMS }

    private NotificationFactory() {}

    public static NotificationSender createSender(Channel channel) {
        return switch (channel) {
            case EMAIL -> new EmailNotificationSender();
            case SMS -> new LegacySmsAdapter(new LegacyThirdPartySmsClient());
        };
    }
}
