package com.hcl.day25;

import com.hcl.day25.NotificationLabConfig.PrototypeAuditToken;
import com.hcl.day25.NotificationLabConfig.SingletonTracker;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import static org.junit.jupiter.api.Assertions.*;

class NotificationLabTest {

    @Test
    void primaryQualifierScopesAndLifecycleWorkCorrectly() {
        EmailNotificationSender emailBean;
        try (AnnotationConfigApplicationContext ctx =
                     new AnnotationConfigApplicationContext(NotificationLabConfig.class)) {

            emailBean = ctx.getBean(EmailNotificationSender.class);
            assertTrue(emailBean.isInitialized(), "@PostConstruct should run on container startup");

            NotificationService service = ctx.getBean(NotificationService.class);
            assertEquals("EMAIL", service.getPrimaryChannel());
            assertEquals("SMS", service.getSmsChannel());
            assertTrue(service.notifyDefault("user@example.com", "Hello").startsWith("[EMAIL -> user@example.com]"));
            assertTrue(service.notifyUrgentSms("9845012345", "OTP").startsWith("[SMS -> 9845012345]"));

            SingletonTracker s1 = ctx.getBean(SingletonTracker.class);
            SingletonTracker s2 = ctx.getBean(SingletonTracker.class);
            assertSame(s1, s2);
            assertEquals(s1.identityHash(), s2.identityHash());

            PrototypeAuditToken p1 = ctx.getBean(PrototypeAuditToken.class);
            PrototypeAuditToken p2 = ctx.getBean(PrototypeAuditToken.class);
            assertNotSame(p1, p2);
            assertNotEquals(p1.identityHash(), p2.identityHash());
        }
        assertTrue(emailBean.isDestroyed(), "@PreDestroy should run on container close");
    }
}
