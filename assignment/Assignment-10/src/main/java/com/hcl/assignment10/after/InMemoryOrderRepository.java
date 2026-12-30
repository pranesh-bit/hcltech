package com.hcl.assignment10.after;

import com.hcl.assignment10.patterns.OrderSummary;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryOrderRepository implements OrderRepository {

    private final Map<String, OrderSummary> store = new ConcurrentHashMap<>();

    @Override
    public void save(OrderSummary order) {
        store.put(order.getOrderId(), order);
    }

    @Override
    public Optional<OrderSummary> findByOrderId(String orderId) {
        return Optional.ofNullable(store.get(orderId));
    }
}
