package com.hcl.assignment10.after;

import com.hcl.assignment10.patterns.OrderSummary;

import java.util.Optional;

/**
 * Repository Pattern abstraction decoupling business service from persistence technology.
 */
public interface OrderRepository {
    void save(OrderSummary order);
    Optional<OrderSummary> findByOrderId(String orderId);
}
