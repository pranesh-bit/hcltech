package com.insurance.claims.model;

import java.util.Objects;

/**
 * System user representing a Policyholder / Customer, Agent, Claims Officer, or Admin.
 */
public class User extends BaseEntity<String> {

    private final String fullName;
    private final String email;
    private final String phone;
    private final UserRole role;

    public User(String userId, String fullName, String email, String phone, UserRole role) {
        super(userId);
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Full name cannot be blank");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Valid email is required");
        }
        this.fullName = fullName.trim();
        this.email = email.trim();
        this.phone = phone == null ? "" : phone.trim();
        this.role = Objects.requireNonNull(role, "User role cannot be null");
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public UserRole getRole() {
        return role;
    }

    @Override
    public String toString() {
        return String.format("%s (%s, %s)", fullName, getId(), role);
    }
}
