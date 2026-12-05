package com.insurance.modernjava.shape;

public record Circle(double radius) implements Shape {
    public Circle {
        if (radius <= 0) {
            throw new IllegalArgumentException("Circle radius must be positive: " + radius);
        }
    }
}
