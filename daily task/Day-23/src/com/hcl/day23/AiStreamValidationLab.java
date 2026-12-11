package com.hcl.day23;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Day 23 Lab: Validating and fixing 3 AI-generated Java Stream pipelines
 * against a deterministic dataset with known expected answers.
 */
public class AiStreamValidationLab {

    public record OrderLine(String orderId, String customer, String category, double amount, boolean paid) {}

    public static List<OrderLine> sampleDataset() {
        return List.of(
                new OrderLine("ORD-1", "Alice", "Electronics", 12000.0, true),
                new OrderLine("ORD-2", "Bob", "Furniture", 18000.0, true),
                new OrderLine("ORD-3", "Alice", "Electronics", 8000.0, true),
                new OrderLine("ORD-4", "Charlie", "Books", 1500.0, false),
                new OrderLine("ORD-5", "Bob", "Electronics", 5000.0, true)
        );
    }

    // -------------------------------------------------------------------------
    // Pipeline 1: Paid revenue per category
    // Buggy AI version mutated an external HashMap inside forEach / parallelStream!
    // Corrected pure Collectors.groupingBy + Collectors.summingDouble:
    // -------------------------------------------------------------------------
    public static Map<String, Double> paidRevenueByCategory(List<OrderLine> orders) {
        return orders.stream()
                .filter(OrderLine::paid)
                .collect(Collectors.groupingBy(
                        OrderLine::category,
                        TreeMap::new,
                        Collectors.summingDouble(OrderLine::amount)
                ));
    }

    // -------------------------------------------------------------------------
    // Pipeline 2: Total spend per customer mapped via Collectors.toMap
    // Buggy AI version used Collectors.toMap(OrderLine::customer, OrderLine::amount)
    // WITHOUT a merge function -> crashed with IllegalStateException: Duplicate key Alice!
    // -------------------------------------------------------------------------
    public static Map<String, Double> totalSpendByCustomer(List<OrderLine> orders) {
        return orders.stream()
                .collect(Collectors.toMap(
                        OrderLine::customer,
                        OrderLine::amount,
                        Double::sum,
                        TreeMap::new
                ));
    }

    // -------------------------------------------------------------------------
    // Pipeline 3: Partition paid vs unpaid order IDs cleanly without external List mutation
    // Buggy AI version populated two shared ArrayLists inside a filter().peek() chain
    // -------------------------------------------------------------------------
    public static Map<Boolean, List<String>> partitionOrderIdsByPayment(List<OrderLine> orders) {
        return orders.stream()
                .collect(Collectors.partitioningBy(
                        OrderLine::paid,
                        Collectors.mapping(OrderLine::orderId, Collectors.toUnmodifiableList())
                ));
    }
}
