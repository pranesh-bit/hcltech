package assignment4;

import java.io.PrintWriter;
import java.io.StringWriter;

/**
 * Console application for Assignment 4: Maven, IDE, and Debugging.
 */
public class Assignment4App {

    public static void main(String[] args) {
        System.out.println("=== Assignment 4: Maven, External Dependency & Debugging ===");

        // 1. External dependency (Apache Commons Lang3) usage
        String customer = PremiumReceiptFormatter.normalizeCustomerName("   pranesh   RAJ   srikanth  ");
        String summary = PremiumReceiptFormatter.summarizeDescription(
                "   Cashless hospitalization claim for   emergency appendectomy surgery  ", 42);
        System.out.println("\n1. Commons Lang3 Sanitization:");
        System.out.println("   Normalized Customer : " + customer);
        System.out.println("   Abbreviated Summary : " + summary);

        // 2. Logical defect vs fixed calculation
        PremiumDiscountCalculator calculator = new PremiumDiscountCalculator();
        double basePremium = 12500.00;
        int discountPercent = 15;
        double buggyNet = calculator.calculateNetPremiumWithIntegerDivisionDefect(basePremium, discountPercent);
        double fixedNet = calculator.calculateNetPremium(basePremium, discountPercent);

        System.out.println("\n2. Breakpoint Defect Comparison (Base=12500.00, Discount=15%):");
        System.out.printf("   Defective (int division 15 / 100) : INR %.2f%n", buggyNet);
        System.out.printf("   Fixed (float division 15 / 100.0) : INR %.2f%n", fixedNet);

        // 3. Reproducible stack trace capture for inspection
        System.out.println("\n3. Reproduced Stack Trace Inspection:");
        PremiumInputParser parser = new PremiumInputParser();
        try {
            parser.parsePremiumAmount("INR 12,500");
        } catch (RuntimeException ex) {
            StringWriter sw = new StringWriter();
            ex.printStackTrace(new PrintWriter(sw));
            System.out.println(sw.toString().trim());
        }
    }
}
