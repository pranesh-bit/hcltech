package com.hcl.assignment10.pricing;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class NoDiscountStrategy implements DiscountStrategy {

    @Override
    public BigDecimal applyDiscount(BigDecimal orderTotal) {
        return orderTotal.setScale(2, RoundingMode.HALF_UP);
    }
}
