package com.hcl.assignment10.after;

import com.hcl.assignment10.patterns.OrderSummary;
import com.hcl.assignment10.pricing.DiscountStrategy;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * AFTER REFACTORING:
 * - Single coordinator responsibility (delegates validation, pricing strategy, persistence, and notifications).
 * - Dependency Inversion + Constructor Injection: depends strictly on abstractions
 *   (OrderRepository, NotificationSender, DiscountStrategy), not concrete implementations.
 */
public class OrderCheckoutService {

    private final OrderValidator validator;
    private final OrderRepository orderRepository;
    private final NotificationSender notificationSender;
    private final DiscountStrategy discountStrategy;

    public OrderCheckoutService(
            OrderValidator validator,
            OrderRepository orderRepository,
            NotificationSender notificationSender,
            DiscountStrategy discountStrategy
    ) {
        this.validator = Objects.requireNonNull(validator);
        this.orderRepository = Objects.requireNonNull(orderRepository);
        this.notificationSender = Objects.requireNonNull(notificationSender);
        this.discountStrategy = Objects.requireNonNull(discountStrategy);
    }

    public OrderSummary placeOrder(String orderId, String recipient, BigDecimal grossAmount, String couponCode) {
        validator.validate(orderId, recipient, grossAmount);
        BigDecimal finalAmount = discountStrategy.applyDiscount(grossAmount);

        OrderSummary summary = OrderSummary.builder()
                .orderId(orderId.strip())
                .recipient(recipient.strip())
                .grossAmount(grossAmount)
                .finalAmount(finalAmount)
                .couponCode(couponCode)
                .build();

        orderRepository.save(summary);
        notificationSender.send(summary.getRecipient(),
                "Order " + summary.getOrderId() + " confirmed. Final amount: INR " + summary.getFinalAmount());
        return summary;
    }
}
