package com.insurance.model;

/**
 * Supported insurance product lines.
 */
public enum ProductType {
    HEALTH,
    MOTOR,
    LIFE;

    public static ProductType fromString(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Product category cannot be blank");
        }
        return ProductType.valueOf(value.trim().toUpperCase());
    }
}
