package com.insurance;

import com.insurance.jpa.service.PremiumCalculator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Day 32 — JUnit 5 parameterized tests and lifecycle assertions for {@link PremiumCalculator}.
 */
class PremiumCalculatorUnitTest {

    private PremiumCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new PremiumCalculator();
    }

    @DisplayName("Calculates proportional BigDecimal premium accurately across coverage ratios")
    @ParameterizedTest(name = "base={0}, limit={1}, requested={2} -> premium={3}")
    @CsvSource({
            "10000.00, 500000.00, 250000.00, 5000.00",
            "15000.00, 1000000.00, 600000.00, 9000.00",
            "25000.00, 5000000.00, 5000000.00, 25000.00",
            "10000.00, 300000.00, 100000.00, 3333.33",
            "10000.00, 500000.00, 1.00, 0.02",
            "10000.00, 300000.00, 200000.00, 6666.67"
    })
    void calculatesProportionalPremium(
            BigDecimal basePremium,
            BigDecimal coverageLimit,
            BigDecimal requestedSumInsured,
            BigDecimal expectedPremium
    ) {
        BigDecimal actual = calculator.calculatePremium(basePremium, coverageLimit, requestedSumInsured);
        assertEquals(0, expectedPremium.compareTo(actual),
                () -> "Expected " + expectedPremium + " but got " + actual);
    }

    @Test
    @DisplayName("Positive: Full sum insured returns exact base premium")
    void fullCoverageMatchesBasePremium() {
        BigDecimal actual = calculator.calculatePremium(
                new BigDecimal("18500.00"),
                new BigDecimal("1000000.00"),
                new BigDecimal("1000000.00")
        );
        assertEquals(0, new BigDecimal("18500.00").compareTo(actual));
    }

    @Test
    @DisplayName("Negative: Rejects non-positive values and requested sum insured exceeding coverage limit")
    void rejectsInvalidInputs() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () ->
                        calculator.calculatePremium(BigDecimal.ZERO, new BigDecimal("500000"), new BigDecimal("100000"))),
                () -> assertThrows(IllegalArgumentException.class, () ->
                        calculator.calculatePremium(new BigDecimal("10000"), BigDecimal.ZERO, new BigDecimal("100000"))),
                () -> assertThrows(IllegalArgumentException.class, () ->
                        calculator.calculatePremium(new BigDecimal("10000"), new BigDecimal("500000"), BigDecimal.ZERO)),
                () -> assertThrows(IllegalArgumentException.class, () ->
                        calculator.calculatePremium(new BigDecimal("10000"), new BigDecimal("500000"), new BigDecimal("600000")))
        );
    }

    @Test
    @DisplayName("Negative: Rejects negative amounts for base premium, coverage limit, and requested sum insured")
    void rejectsNegativeAmounts() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () ->
                        calculator.calculatePremium(new BigDecimal("-100.00"), new BigDecimal("500000"), new BigDecimal("100000"))),
                () -> assertThrows(IllegalArgumentException.class, () ->
                        calculator.calculatePremium(new BigDecimal("10000"), new BigDecimal("-500000"), new BigDecimal("100000"))),
                () -> assertThrows(IllegalArgumentException.class, () ->
                        calculator.calculatePremium(new BigDecimal("10000"), new BigDecimal("500000"), new BigDecimal("-1.00")))
        );
    }

    @Test
    @DisplayName("Negative: Rejects null inputs for any financial parameter")
    void rejectsNullInputs() {
        assertAll(
                () -> assertThrows(NullPointerException.class, () ->
                        calculator.calculatePremium(null, new BigDecimal("500000"), new BigDecimal("100000"))),
                () -> assertThrows(NullPointerException.class, () ->
                        calculator.calculatePremium(new BigDecimal("10000"), null, new BigDecimal("100000"))),
                () -> assertThrows(NullPointerException.class, () ->
                        calculator.calculatePremium(new BigDecimal("10000"), new BigDecimal("500000"), null))
        );
    }
}
