package com.insurance.concurrency;

import com.insurance.concurrency.model.AggregationReport;
import com.insurance.concurrency.model.ClaimEligibilityResult;
import com.insurance.concurrency.model.NotificationDeliveryResult;
import com.insurance.concurrency.service.InsuranceAsyncWorkflowService;
import com.insurance.concurrency.service.InsuranceAsyncWorkflowService.NotificationRequest;
import com.insurance.concurrency.service.PriceAggregator;
import com.insurance.concurrency.service.PriceAggregator.SupplierSpec;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ConcurrencyEssentialsTest {

    @Test
    void asyncPriceAggregatorsAreFasterThanSequentialExecution() {
        PriceAggregator aggregator = new PriceAggregator();
        List<SupplierSpec> suppliers = List.of(
                new SupplierSpec("S1", new BigDecimal("1200.00"), 300L, false),
                new SupplierSpec("S2", new BigDecimal("1050.00"), 350L, false),
                new SupplierSpec("S3", new BigDecimal("1150.00"), 300L, false)
        );

        AggregationReport sequential = aggregator.fetchSequentially(suppliers);
        AggregationReport executor = aggregator.fetchWithExecutorService(suppliers);
        AggregationReport completable = aggregator.fetchWithCompletableFuture(suppliers);

        assertEquals(new BigDecimal("1050.00"), sequential.lowestValidQuote().price());
        assertEquals(new BigDecimal("1050.00"), executor.lowestValidQuote().price());
        assertEquals(new BigDecimal("1050.00"), completable.lowestValidQuote().price());

        assertTrue(sequential.totalElapsedMs() >= 850L, "Sequential must sum delays");
        assertTrue(executor.totalElapsedMs() < sequential.totalElapsedMs(), "ExecutorService should beat sequential");
        assertTrue(completable.totalElapsedMs() < sequential.totalElapsedMs(), "CompletableFuture should beat sequential");
    }

    @Test
    void handlesSingleSupplierFailureGracefullyWithExceptionally() {
        PriceAggregator aggregator = new PriceAggregator();
        List<SupplierSpec> suppliers = List.of(
                new SupplierSpec("S1", new BigDecimal("1200.00"), 100L, false),
                new SupplierSpec("S2", new BigDecimal("999.00"), 100L, true),
                new SupplierSpec("S3", new BigDecimal("1150.00"), 100L, false)
        );

        AggregationReport report = aggregator.fetchWithCompletableFuture(suppliers);
        assertEquals(3, report.quotes().size());
        assertTrue(report.quotes().get(1).fallbackUsed());
        assertEquals("S3", report.lowestValidQuote().supplierName());
    }

    @Test
    void combinesParallelInsuranceClaimEligibilityChecks() {
        InsuranceAsyncWorkflowService service = new InsuranceAsyncWorkflowService();
        ClaimEligibilityResult result = service.checkClaimEligibilityAsync(
                "POL-HLT-1001", true,
                new BigDecimal("500000.00"),
                new BigDecimal("100000.00"),
                new BigDecimal("150000.00"),
                200L
        );

        assertTrue(result.eligibleForClaimAmount());
        assertEquals(new BigDecimal("400000.00"), result.remainingCoverage());
        assertTrue(result.elapsedMs() < 380L, "Two 200ms checks should run in parallel");
    }

    @Test
    void sendsBulkInsuranceNotificationsWithoutCrashingOnPartialFailure() {
        InsuranceAsyncWorkflowService service = new InsuranceAsyncWorkflowService();
        List<NotificationDeliveryResult> results = service.sendBulkNotificationsAsync(
                List.of(
                        new NotificationRequest("a@insurance.com", "POL-1", "Approved", false),
                        new NotificationRequest("b@insurance.com", "POL-2", "Settled", true),
                        new NotificationRequest("c@insurance.com", "POL-3", "Renewed", false)
                ),
                100L
        );

        assertEquals(3, results.size());
        assertTrue(results.get(0).delivered());
        assertFalse(results.get(1).delivered());
        assertTrue(results.get(1).statusMessage().contains("Queued for retry"));
        assertTrue(results.get(2).delivered());
    }
}
