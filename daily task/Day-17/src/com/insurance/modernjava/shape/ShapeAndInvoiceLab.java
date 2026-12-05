package com.insurance.modernjava.shape;

/**
 * Pattern matching switch expression and Text Block invoice generator for the Shape & Invoice Lab.
 */
public final class ShapeAndInvoiceLab {

    private ShapeAndInvoiceLab() {
    }

    /**
     * Exhaustive pattern-matching switch over sealed Shape hierarchy (no default branch needed).
     */
    public static double calculateArea(Shape shape) {
        return switch (shape) {
            case Circle c -> Math.PI * c.radius() * c.radius();
            case Rectangle r -> r.width() * r.height();
            case Triangle t -> 0.5 * t.base() * t.height();
        };
    }

    /**
     * Pattern matching for instanceof example.
     */
    public static String describeShape(Shape shape) {
        if (shape instanceof Circle c) {
            return String.format("Circle (r=%.2f) -> area=%.2f", c.radius(), calculateArea(c));
        }
        if (shape instanceof Rectangle r) {
            return String.format("Rectangle (%.2f x %.2f) -> area=%.2f", r.width(), r.height(), calculateArea(r));
        }
        if (shape instanceof Triangle t) {
            return String.format("Triangle (b=%.2f, h=%.2f) -> area=%.2f", t.base(), t.height(), calculateArea(t));
        }
        throw new IllegalStateException("Unexpected shape: " + shape);
    }

    /**
     * Builds an invoice email using a Java Text Block.
     */
    public static String formatInvoiceEmail(String customerName, String invoiceId, double amount) {
        String cleanCustomer = customerName.strip();
        return """
                Subject: Invoice %s — Confirmation
                ========================================
                Dear %s,

                Thank you for your business. Please find your invoice details below:
                  - Invoice Reference : %s
                  - Total Amount Due  : INR %.2f

                Regards,
                Billing Team
                """.formatted(invoiceId, cleanCustomer, invoiceId, amount);
    }
}
