package assignment4;

import org.apache.commons.lang3.Validate;

/**
 * Calculates discounted annual insurance premiums.
 * Demonstrates fixing a subtle integer-division logical defect discovered via breakpoints.
 */
public class PremiumDiscountCalculator {

    /**
     * Calculates net premium after applying an integer loyalty discount percentage (0-50%).
     *
     * <p>Original logical defect (before fix):
     * {@code double discountAmount = (discountPercent / 100) * basePremium;}
     * Because {@code discountPercent} and {@code 100} are both {@code int}, integer division
     * truncated any percentage below 100 (e.g., 15 / 100) to {@code 0}, yielding zero discount.</p>
     *
     * @param basePremium     positive base premium in INR
     * @param discountPercent loyalty discount percentage (0 to 50)
     * @return net payable premium rounded to 2 decimal places
     */
    public double calculateNetPremium(double basePremium, int discountPercent) {
        Validate.isTrue(basePremium > 0, "Base premium must be positive: %f", basePremium);
        Validate.isTrue(discountPercent >= 0 && discountPercent <= 50,
                "Discount percent must be between 0 and 50: %d", discountPercent);

        // Fixed floating-point division (100.0 instead of int 100)
        double discountFactor = discountPercent / 100.0;
        double discountAmount = basePremium * discountFactor;
        double netPremium = basePremium - discountAmount;
        return Math.round(netPremium * 100.0) / 100.0;
    }

    /**
     * Intentionally preserves the original buggy calculation solely for debugging comparison.
     */
    double calculateNetPremiumWithIntegerDivisionDefect(double basePremium, int discountPercent) {
        double discountFactor = discountPercent / 100; // Logical defect: int / int truncates to 0
        double discountAmount = basePremium * discountFactor;
        return basePremium - discountAmount;
    }
}
