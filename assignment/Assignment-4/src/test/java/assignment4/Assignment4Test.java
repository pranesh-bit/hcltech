package assignment4;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class Assignment4Test {

    @Test
    void normalizesCustomerNameAndAbbreviatesDescription() {
        assertEquals("Pranesh Raj",
                PremiumReceiptFormatter.normalizeCustomerName("  PRANESH   raj  "));
        assertEquals("Cashless hospitalization...",
                PremiumReceiptFormatter.summarizeDescription("Cashless   hospitalization claim", 27));
    }

    @Test
    void calculatesDiscountedPremiumWithoutIntegerTruncationDefect() {
        PremiumDiscountCalculator calculator = new PremiumDiscountCalculator();

        // Demonstrates the defect: 15 / 100 == 0 in int arithmetic
        assertEquals(12500.00,
                calculator.calculateNetPremiumWithIntegerDivisionDefect(12500.00, 15), 0.001);

        // Corrected method applies full 15% discount
        assertEquals(10625.00, calculator.calculateNetPremium(12500.00, 15), 0.001);
        assertEquals(9000.00, calculator.calculateNetPremium(10000.00, 10), 0.001);
    }

    @Test
    void rejectsInvalidDiscountRange() {
        PremiumDiscountCalculator calculator = new PremiumDiscountCalculator();
        assertThrows(IllegalArgumentException.class, () -> calculator.calculateNetPremium(5000.0, 60));
        assertThrows(IllegalArgumentException.class, () -> calculator.calculateNetPremium(-100.0, 10));
    }

    @Test
    void parsesValidNumericTextAndThrowsNumberFormatOnCurrencyPrefix() {
        PremiumInputParser parser = new PremiumInputParser();
        assertEquals(12500.50, parser.parsePremiumAmount(" 12500.50 "), 0.001);
        assertThrows(NumberFormatException.class, () -> parser.parsePremiumAmount("INR 12,500"));
    }
}
