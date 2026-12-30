package com.hcl.assignment10.pricing;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class FlatThresholdDiscountStrategy implements DiscountStrategy {

    private final BigDecimal minimumSpend;
    private final BigDecimal flatDiscount;

    public FlatThresholdDiscountStrategy(BigDecimal minimumSpend, BigDecimal flatDiscount) {
        this.minimumSpend = minimumSpend;
        this.flatDiscount = flatDiscount;
    }

    @Override
    public BigDecimal applyDiscount(BigDecimal orderTotal) {
        BigDecimal payable = orderTotal.compareTo(minimumSpend) >= 0
                ? orderTotal.subtract(flatDiscount).max(BigDecimal.ZERO)
                : orderTotal;
        return payable.setScale(2, RoundingMode.HALF_UP);
    }
}
