package com.insurance.subscription.app;

import com.insurance.subscription.exception.SubscriptionNotFoundException;
import com.insurance.subscription.model.Subscription;
import com.insurance.subscription.model.SubscriptionPlan;
import com.insurance.subscription.model.SubscriptionSummary;
import com.insurance.subscription.service.LegacyNullLookupService;
import com.insurance.subscription.service.SubscriptionCalculator;
import com.insurance.subscription.service.SubscriptionLookupService;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Day 15 console application demonstrating java.time subscription calculations
 * (expiry, remaining days, grace periods, IST/UTC conversions) and Optional lookup refactoring.
 */
public class SubscriptionCalculatorApplication {

    private static final DateTimeFormatter TS_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm z");

    public static void main(String[] args) {
        SubscriptionCalculator calculator = new SubscriptionCalculator();

        // Fixed reference timestamp in IST for deterministic output
        ZonedDateTime asOfIst = ZonedDateTime.of(2026, 3, 15, 10, 30, 0, 0, SubscriptionCalculator.IST_ZONE);

        List<Subscription> subscriptions = List.of(
                new Subscription("SUB-101", "Aarav Sharma", "aarav@insurance.io",
                        SubscriptionPlan.ANNUAL,
                        ZonedDateTime.of(2025, 6, 1, 9, 0, 0, 0, SubscriptionCalculator.IST_ZONE), true),
                new Subscription("SUB-102", "Bhavya Nair", "bhavya@insurance.io",
                        SubscriptionPlan.MONTHLY,
                        ZonedDateTime.of(2026, 2, 20, 2, 15, 0, 0, SubscriptionCalculator.IST_ZONE), true),
                new Subscription("SUB-103", "Chirag Patel", "chirag@insurance.io",
                        SubscriptionPlan.QUARTERLY,
                        ZonedDateTime.of(2025, 12, 12, 14, 0, 0, 0, SubscriptionCalculator.IST_ZONE), false),
                new Subscription("SUB-104", "Divya Iyer", "divya@insurance.io",
                        SubscriptionPlan.MONTHLY,
                        ZonedDateTime.of(2026, 1, 31, 18, 45, 0, 0, SubscriptionCalculator.IST_ZONE), false),
                new Subscription("SUB-105", "Eshan Verma", "eshan@insurance.io",
                        SubscriptionPlan.MONTHLY,
                        ZonedDateTime.of(2026, 1, 10, 11, 0, 0, 0, SubscriptionCalculator.IST_ZONE), false)
        );

        System.out.println("=====================================================================================================");
        System.out.println("  DAY 15: SUBSCRIPTION CALCULATOR (java.time & Optional Lookup Refactoring)");
        System.out.println("  Reference Time (IST): " + asOfIst.format(TS_FORMAT)
                + " | (UTC): " + calculator.toUtc(asOfIst).format(TS_FORMAT));
        System.out.println("=====================================================================================================");

        System.out.printf("%-8s %-14s %-10s %-22s %-22s %7s %8s %-15s%n",
                "ID", "Customer", "Plan", "Expiry (IST)", "Expiry (UTC)", "DaysRem", "GraceRem", "Status");
        System.out.println("-----------------------------------------------------------------------------------------------------");

        for (Subscription sub : subscriptions) {
            SubscriptionSummary s = calculator.summarize(sub, asOfIst);
            System.out.printf("%-8s %-14s %-10s %-22s %-22s %7d %8d %-15s%n",
                    s.subscriptionId(),
                    s.customerName(),
                    s.plan(),
                    s.expiryIst().format(TS_FORMAT),
                    s.expiryUtc().format(TS_FORMAT),
                    s.daysRemaining(),
                    s.graceDaysRemaining(),
                    s.status());
        }

        System.out.println("\n=== IST <-> UTC Conversion Spotlight (Early Morning IST Rollover) ===");
        Subscription earlyMorningSub = subscriptions.get(1);
        SubscriptionSummary earlySummary = calculator.summarize(earlyMorningSub, asOfIst);
        System.out.println("Start IST : " + earlySummary.startIst().format(TS_FORMAT));
        System.out.println("Start UTC : " + earlySummary.startUtc().format(TS_FORMAT));
        System.out.println("Round-trip back to IST : " + calculator.toIst(earlySummary.startUtc()).format(TS_FORMAT));

        System.out.println("\n=== Optional Lookup Refactoring Demo ===");
        LegacyNullLookupService legacyService = new LegacyNullLookupService(subscriptions);
        SubscriptionLookupService refactoredService = new SubscriptionLookupService(subscriptions, calculator);

        Subscription legacyResult = legacyService.findById("SUB-999");
        System.out.println("Legacy findById(\"SUB-999\") returned raw null? " + (legacyResult == null));

        refactoredService.findById("SUB-102")
                .map(sub -> calculator.summarize(sub, asOfIst))
                .ifPresent(s -> System.out.println("Refactored Optional findById(\"SUB-102\") -> "
                        + s.customerName() + " | Status: " + s.status()
                        + " | Days Remaining: " + s.daysRemaining()));

        String missingMessage = refactoredService.findUsableSummaryById("SUB-105", asOfIst)
                .map(s -> s.customerName() + " is usable")
                .orElse("SUB-105 is expired or unavailable");
        System.out.println("Refactored findUsableSummaryById(\"SUB-105\") -> " + missingMessage);

        try {
            refactoredService.getByIdOrThrow("SUB-999");
        } catch (SubscriptionNotFoundException ex) {
            System.out.println("orElseThrow caught SubscriptionNotFoundException -> "
                    + ex.getMessage() + " (key=" + ex.getLookupKey() + ")");
        }
    }
}
