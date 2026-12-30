package com.hcl.assignment10.pricing;

import java.math.BigDecimal;

/**
 * Strategy abstraction for interchangeable order discount algorithms.
 */
public interface DiscountStrategy {
    BigDecimal applyDiscount(BigDecimal orderTotal);
}
