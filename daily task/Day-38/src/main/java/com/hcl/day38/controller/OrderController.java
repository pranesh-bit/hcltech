package com.hcl.day38.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

/**
 * Demonstrates ownership enforcement (preventing Insecure Direct Object Reference - IDOR).
 */
@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    public record BookOrder(Long id, String ownerUsername, String bookTitle) {}

    private static final Map<Long, BookOrder> ORDERS = Map.of(
            101L, new BookOrder(101L, "alice", "Effective Java"),
            102L, new BookOrder(102L, "bob", "Clean Code")
    );

    @GetMapping("/{orderId}")
    public BookOrder getOrder(@PathVariable Long orderId, Authentication authentication) {
        BookOrder order = ORDERS.get(orderId);
        if (order == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found");
        }
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!isAdmin && !order.ownerUsername().equals(authentication.getName())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "IDOR prevented: you do not own this order");
        }
        return order;
    }
}
