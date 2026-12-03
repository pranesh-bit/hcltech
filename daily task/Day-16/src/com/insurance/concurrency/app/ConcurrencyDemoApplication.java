package com.insurance.concurrency.app;

import com.insurance.concurrency.model.AggregationReport;
import com.insurance.concurrency.model.ClaimEligibilityResult;
import com.insurance.concurrency.model.NotificationDeliveryResult;
import com.insurance.concurrency.model.SupplierQuote;
import com.insurance.concurrency.service.InsuranceAsyncWorkflowService;
import com.insurance.concurrency.service.InsuranceAsyncWorkflowService.NotificationRequest;
import com.insurance.concurrency.service.PriceAggregator;
import com.insurance.concurrency.service.PriceAggregator.SupplierSpec;

import java.math.BigDecimal;
import java.util.List;

/**
 * Console demo comparing Sequential vs ExecutorService+Callable vs CompletableFuture.allOf
 * and running the Insurance Policy & Claims CompletableFuture Concept Hook.
 */
public class ConcurrencyDemoApplication {

    public static void main(String[] args) {
        System.out.println("================================================================================");
        System.out.println("   Day 16: Concurrency Essentials (Callable, Future & CompletableFuture)        ");
        System.out.println("================================================================================");

        PriceAggregator aggregator = new PriceAggregator();
        List<SupplierSpec> slowSuppliers = PriceAggregator.defaultSlowSuppliers();

        // 1. Price Aggregator Timing Comparison
        AggregationReport seqReport = aggregator.fetchSequentially(slowSuppliers);
        AggregationReport execReport = aggregator.fetchWithExecutorService(slowSuppliers);
        AggregationReport cfReport = aggregator.fetchWithCompletableFuture(slowSuppliers);

        System.out.println("\n--- 1. Price Aggregator Timing Comparison (3 Slow Suppliers: 1.1s, 1.6s, 1.3s) ---");
        printReport(seqReport);
        printReport(execReport);
        printReport(cfReport);

        // 2. Failure Handling with exceptionally()
        System.out.println("\n--- 2. CompletableFuture Failure Handling with exceptionally() ---");
        List<SupplierSpec> partialFailureSuppliers = List.of(
                new SupplierSpec("Supplier-Alpha", new BigDecimal("1499.00"), 300L, false),
                new SupplierSpec("Supplier-Beta", new BigDecimal("1349.00"), 300L, true),
                new SupplierSpec("Supplier-Gamma", new BigDecimal("1425.00"), 300L, false)
        );
        AggregationReport resilientReport = aggregator.fetchWithCompletableFuture(partialFailureSuppliers);
        printReport(resilientReport);

        // 3. Insurance Policy & Claims Concept Hook
        System.out.println("\n--- 3. Insurance Concept Hook: Parallel Claim Check & Bulk Notifications ---");
        InsuranceAsyncWorkflowService insuranceAsync = new InsuranceAsyncWorkflowService();
        ClaimEligibilityResult eligibility = insuranceAsync.checkClaimEligibilityAsync(
                "POL-HLT-1001",
                true,
                new BigDecimal("500000.00"),
                new BigDecimal("120000.00"),
                new BigDecimal("150000.00"),
                350L
        );
        System.out.printf("   Eligibility (%s): %s | Elapsed: %d ms%n",
                eligibility.policyNumber(), eligibility.summary(), eligibility.elapsedMs());

        List<NotificationDeliveryResult> notifications = insuranceAsync.sendBulkNotificationsAsync(
                List.of(
                        new NotificationRequest("pranesh@insurance.com", "POL-HLT-1001", "Claim CLM-5001 settled", false),
                        new NotificationRequest("anita@insurance.com", "POL-MOT-1002", "Policy renewal reminder", true),
                        new NotificationRequest("vikram@insurance.com", "POL-LIF-1003", "Quote QUO-105 ready", false)
                ),
                250L
        );
        notifications.forEach(n -> System.out.printf("   Notify %-24s | %-12s | Delivered=%s | %s%n",
                n.recipientEmail(), n.policyNumber(), n.delivered(), n.statusMessage()));
    }

    private static void printReport(AggregationReport report) {
        String best = report.lowestValidQuote() == null
                ? "None"
                : report.lowestValidQuote().supplierName() + " (INR " + report.lowestValidQuote().price() + ")";
        System.out.printf("   %-28s | Elapsed: %4d ms | Lowest Valid: %s%n",
                report.executionMode(), report.totalElapsedMs(), best);
        for (SupplierQuote q : report.quotes()) {
            System.out.printf("      - %-15s | Price=%-10s | Fallback=%-5s | %s%n",
                    q.supplierName(), q.price(), q.fallbackUsed(), q.note());
        }
    }
}
