package com.hcl.day25;

import com.hcl.day25.NotificationLabConfig.PrototypeAuditToken;
import com.hcl.day25.NotificationLabConfig.SingletonTracker;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class NotificationLabApp {

    public static void main(String[] args) {
        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(NotificationLabConfig.class)) {

            NotificationService service = context.getBean(NotificationService.class);
            System.out.println("Default (@Primary) send: " + service.notifyDefault("aarav@example.com", "Policy issued"));
            System.out.println("Qualifier (@Qualifier smsSender) send: " + service.notifyUrgentSms("9876543210", "Claim approved"));

            SingletonTracker s1 = context.getBean(SingletonTracker.class);
            SingletonTracker s2 = context.getBean(SingletonTracker.class);
            System.out.printf("SingletonTracker hashes: s1=%d, s2=%d (same=%b)%n",
                    s1.identityHash(), s2.identityHash(), s1 == s2);

            PrototypeAuditToken p1 = context.getBean(PrototypeAuditToken.class);
            PrototypeAuditToken p2 = context.getBean(PrototypeAuditToken.class);
            System.out.printf("PrototypeAuditToken hashes: p1=%d, p2=%d (same=%b)%n",
                    p1.identityHash(), p2.identityHash(), p1 == p2);
        }
    }
}
