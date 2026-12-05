package assignment4;

import org.apache.commons.lang3.StringUtils;

/**
 * Parses raw premium strings and provides a reproducible stack trace scenario
 * for Task 5 (stack trace inspection).
 */
public class PremiumInputParser {

    public double parsePremiumAmount(String rawAmount) {
        String cleaned = cleanCurrencyText(rawAmount);
        return convertToDouble(cleaned);
    }

    private String cleanCurrencyText(String rawAmount) {
        if (StringUtils.isBlank(rawAmount)) {
            throw new IllegalArgumentException("Premium text cannot be blank");
        }
        return StringUtils.normalizeSpace(rawAmount);
    }

    private double convertToDouble(String normalized) {
        // Fails with NumberFormatException if currency symbol/commas like "INR 12,500" are left in
        return Double.parseDouble(normalized);
    }
}
