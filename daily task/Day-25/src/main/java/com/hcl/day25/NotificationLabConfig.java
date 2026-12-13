package com.hcl.day25;

import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;

import java.util.UUID;

@Configuration
@ComponentScan("com.hcl.day25")
public class NotificationLabConfig {

    @Bean
    public SingletonTracker singletonTracker() {
        return new SingletonTracker();
    }

    @Bean
    @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
    public PrototypeAuditToken prototypeAuditToken() {
        return new PrototypeAuditToken(UUID.randomUUID().toString());
    }

    public static class SingletonTracker {
        public int identityHash() {
            return System.identityHashCode(this);
        }
    }

    public static class PrototypeAuditToken {
        private final String tokenId;

        public PrototypeAuditToken(String tokenId) {
            this.tokenId = tokenId;
        }

        public String getTokenId() {
            return tokenId;
        }

        public int identityHash() {
            return System.identityHashCode(this);
        }
    }
}
