package com.hcl.assignment10.pricing;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class PercentageDiscountStrategy implements DiscountStrategy {

    private final BigDecimal rate;

    public PercentageDiscountStrategy(BigDecimal percentRate) {
        if (percentRate == null || percentRate.compareTo(BigDecimal.ZERO) < 0
                || percentRate.compareTo(BigDecimal.ONE) > 0) {
            throw new IllegalArgumentException("Percent rate must be between 0.0 and 1.0");
        }
        this.rate = percentRate;
    }

    @Override
    public BigDecimal applyDiscount(BigDecimal orderTotal) {
        BigDecimal factor = BigDecimal.ONE.subtract(rate);
        return orderTotal.multiply(factor).setScale(2, RoundingMode.HALF_UP);
    }
}
