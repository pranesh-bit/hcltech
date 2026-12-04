package com.insurance.modernjava;

import com.insurance.modernjava.insurance.ClaimWorkflowState;
import com.insurance.modernjava.insurance.InsuranceModernApiService;
import com.insurance.modernjava.insurance.PolicySummaryRecord;
import com.insurance.modernjava.shape.Circle;
import com.insurance.modernjava.shape.Rectangle;
import com.insurance.modernjava.shape.Shape;
import com.insurance.modernjava.shape.ShapeAndInvoiceLab;
import com.insurance.modernjava.shape.Triangle;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Day 17 Lab: Demonstrates Java 9-21 features (Records, Sealed Interfaces,
 * Pattern Matching Switch/instanceof, Text Blocks, var, Immutable Collections,
 * and modern String methods) + Insurance Policy & Claims Concept Hook.
 */
public class ModernJavaLab {

    public static void main(String[] args) {
        String divider = "=".repeat(78);
        System.out.println(divider);
        System.out.println("   Day 17: Java 9-21 Features + Immutable Collections & Modern APIs");
        System.out.println(divider);

        // 1. Sealed Interface + Records + Exhaustive Pattern-Matching Switch
        System.out.println("\n--- 1. Shape & Invoice Lab (Sealed Interface + Records + Switch) ---");
        var shapes = List.<Shape>of(
                new Circle(5.0),
                new Rectangle(4.0, 6.0),
                new Triangle(3.0, 8.0)
        );
        for (var shape : shapes) {
            System.out.println("   " + ShapeAndInvoiceLab.describeShape(shape));
        }

        // 2. Text Block Invoice Template
        System.out.println("\n--- 2. Text Block Invoice Template ---");
        var invoice = ShapeAndInvoiceLab.formatInvoiceEmail("   Pranesh Raj   ", "INV-2026-01", 14750.00);
        System.out.println(invoice);

        // 3. Immutable Collections (List.of, Set.of, Map.of)
        System.out.println("--- 3. Immutable Collections (List.of, Set.of, Map.of) ---");
        var categories = List.of("HEALTH", "MOTOR", "LIFE");
        var roles = Set.of("ADMIN", "AGENT", "POLICYHOLDER", "CLAIMS_OFFICER");
        var gstRates = Map.of("HEALTH", 0.18, "MOTOR", 0.18, "LIFE", 0.18);
        System.out.println("   Categories: " + categories + " | Roles: " + roles.size() + " | Rates: " + gstRates);
        try {
            categories.add("TRAVEL");
        } catch (UnsupportedOperationException ex) {
            System.out.println("   Caught expected UnsupportedOperationException on List.of().add()");
        }

        // 4. Modern String APIs: strip, isBlank, lines, repeat
        System.out.println("\n--- 4. Modern String APIs (strip, isBlank, lines, repeat) ---");
        String rawInput = "   \n  POL-HLT-1001  \n   \n  POL-MOT-1002 \n";
        List<String> cleanedLines = rawInput.lines()
                .map(String::strip)
                .filter(line -> !line.isBlank())
                .toList();
        System.out.println("   Cleaned non-blank policy lines: " + cleanedLines);

        // 5. Insurance Concept Hook: DTO Records + Sealed Status + Text Block Template
        System.out.println("\n--- 5. Insurance Concept Hook: Records, Sealed Claim Status & Notification ---");
        var policyDto = new PolicySummaryRecord(
                "POL-HLT-1001",
                "Pranesh Raj",
                "HEALTH",
                new BigDecimal("500000.00"),
                new BigDecimal("14750.00"),
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2027, 1, 1)
        );
        var claimState = new ClaimWorkflowState.PartiallyApproved(
                "CLM-5001",
                new BigDecimal("120000.00"),
                new BigDecimal("105000.00"),
                "Standard non-medical consumables deducted"
        );
        System.out.println("   Settlement Eligible? " + InsuranceModernApiService.canProceedToSettlement(claimState));
        System.out.println(InsuranceModernApiService.buildClaimNotificationEmail(policyDto, claimState));
    }
}
