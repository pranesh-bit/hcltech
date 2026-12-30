package com.hcl.assignment10;

import com.hcl.assignment10.after.InMemoryOrderRepository;
import com.hcl.assignment10.after.NotificationSender;
import com.hcl.assignment10.after.OrderCheckoutService;
import com.hcl.assignment10.after.OrderRepository;
import com.hcl.assignment10.after.OrderValidator;
import com.hcl.assignment10.patterns.EmailNotificationSender;
import com.hcl.assignment10.patterns.LegacySmsAdapter;
import com.hcl.assignment10.patterns.LegacyThirdPartySmsClient;
import com.hcl.assignment10.patterns.NotificationFactory;
import com.hcl.assignment10.patterns.OrderSummary;
import com.hcl.assignment10.pricing.FlatThresholdDiscountStrategy;
import com.hcl.assignment10.pricing.NoDiscountStrategy;
import com.hcl.assignment10.pricing.PercentageDiscountStrategy;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Assignment10SolidAndPatternsTest {

    @Test
    void refactoredServiceUsesConstructorInjectionAndInterchangeableStrategies() {
        OrderRepository repository = new InMemoryOrderRepository();
        List<String> sentMessages = new ArrayList<>();
        NotificationSender spySender = (recipient, msg) -> sentMessages.add(recipient + "|" + msg);

        // Algorithm 1: 10% percentage discount
        OrderCheckoutService percentCheckout = new OrderCheckoutService(
                new OrderValidator(),
                repository,
                spySender,
                new PercentageDiscountStrategy(new BigDecimal("0.10"))
        );

        OrderSummary discounted = percentCheckout.placeOrder(
                "ORD-101", "pranesh@example.com", new BigDecimal("2000.00"), "SAVE10");
        assertEquals(0, new BigDecimal("1800.00").compareTo(discounted.getFinalAmount()));
        assertEquals("SAVE10", discounted.getCouponCode());
        assertTrue(repository.findByOrderId("ORD-101").isPresent());
        assertEquals(1, sentMessages.size());

        // Algorithm 2: Flat threshold discount (INR 500 off when >= 3000)
        OrderCheckoutService flatCheckout = new OrderCheckoutService(
                new OrderValidator(),
                repository,
                spySender,
                new FlatThresholdDiscountStrategy(new BigDecimal("3000.00"), new BigDecimal("500.00"))
        );
        OrderSummary flatOrder = flatCheckout.placeOrder(
                "ORD-102", "pranesh@example.com", new BigDecimal("3500.00"), "FLAT500");
        assertEquals(0, new BigDecimal("3000.00").compareTo(flatOrder.getFinalAmount()));

        // Algorithm 3: No discount
        OrderCheckoutService regularCheckout = new OrderCheckoutService(
                new OrderValidator(), repository, spySender, new NoDiscountStrategy());
        OrderSummary regularOrder = regularCheckout.placeOrder(
                "ORD-103", "pranesh@example.com", new BigDecimal("999.00"), null);
        assertEquals(0, new BigDecimal("999.00").compareTo(regularOrder.getFinalAmount()));
    }

    @Test
    void validatorFactoryAdapterAndBuilderBehaveCorrectly() {
        OrderValidator validator = new OrderValidator();
        assertThrows(IllegalArgumentException.class,
                () -> validator.validate(" ", "user@example.com", BigDecimal.TEN));

        // Factory
        NotificationSender emailSender = NotificationFactory.createSender(NotificationFactory.Channel.EMAIL);
        assertInstanceOf(EmailNotificationSender.class, emailSender);
        emailSender.send("a@b.com", "Hello");
        assertTrue(((EmailNotificationSender) emailSender).getLastSentLog().contains("EMAIL to=a@b.com"));

        // Adapter
        LegacyThirdPartySmsClient legacySms = new LegacyThirdPartySmsClient();
        NotificationSender smsAdapter = new LegacySmsAdapter(legacySms);
        smsAdapter.send("9876543210", "Policy Issued");
        assertEquals("SMS[1] -> 9876543210: Policy Issued", legacySms.getLastDispatched());

        // Builder missing required field
        assertThrows(NullPointerException.class, () -> OrderSummary.builder().orderId("ORD-1").build());
    }
}
