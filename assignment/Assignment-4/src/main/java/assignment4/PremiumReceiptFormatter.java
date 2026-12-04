package assignment4;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Validate;

/**
 * Formats and validates customer & policy receipt inputs using Apache Commons Lang3.
 */
public final class PremiumReceiptFormatter {

    private PremiumReceiptFormatter() {
    }

    /**
     * Normalizes messy user input (extra spaces, inconsistent casing) using StringUtils.
     */
    public static String normalizeCustomerName(String rawName) {
        Validate.notBlank(rawName, "Customer name must not be blank");
        String collapsed = StringUtils.normalizeSpace(rawName);
        String[] parts = collapsed.split(" ");
        StringBuilder formatted = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) {
                formatted.append(' ');
            }
            formatted.append(StringUtils.capitalize(parts[i].toLowerCase()));
        }
        return formatted.toString();
    }

    /**
     * Abbreviates long claim descriptions safely for summary receipts.
     */
    public static String summarizeDescription(String rawDescription, int maxLength) {
        String normalized = StringUtils.normalizeSpace(StringUtils.defaultString(rawDescription));
        if (normalized.isEmpty()) {
            return "No description provided";
        }
        return StringUtils.abbreviate(normalized, Math.max(4, maxLength));
    }
}
