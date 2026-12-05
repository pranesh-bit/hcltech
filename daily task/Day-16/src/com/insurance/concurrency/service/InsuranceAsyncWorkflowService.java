package com.insurance.concurrency.service;

import com.insurance.concurrency.model.ClaimEligibilityResult;
import com.insurance.concurrency.model.NotificationDeliveryResult;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Insurance Policy & Claims Concept Hook:
 * Uses CompletableFuture for (1) parallel claim eligibility verification via thenCombine,
 * and (2) parallel bulk policyholder notifications via allOf + exceptionally.
 */
public class InsuranceAsyncWorkflowService {

    public record NotificationRequest(String recipientEmail, String policyNumber, String message, boolean simulateFailure) {
    }

    /**
     * Runs policy-status check and remaining-coverage lookup concurrently and combines
     * both results with {@code thenCombine}.
     */
    public ClaimEligibilityResult checkClaimEligibilityAsync(
            String policyNumber,
            boolean isPolicyActive,
            BigDecimal sumInsured,
            BigDecimal settledAmount,
            BigDecimal requestedAmount,
            long ioLatencyMs
    ) {
        Objects.requireNonNull(policyNumber, "Policy number is required");
        Objects.requireNonNull(sumInsured, "Sum insured is required");
        Objects.requireNonNull(settledAmount, "Settled amount is required");
        Objects.requireNonNull(requestedAmount, "Requested amount is required");

        long startNs = System.nanoTime();
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            CompletableFuture<Boolean> activeCheckFuture = CompletableFuture.supplyAsync(() -> {
                simulateIo(ioLatencyMs);
                return isPolicyActive;
            }, pool);

            CompletableFuture<BigDecimal> coverageCheckFuture = CompletableFuture.supplyAsync(() -> {
                simulateIo(ioLatencyMs);
                return sumInsured.subtract(settledAmount).max(BigDecimal.ZERO);
            }, pool);

            ClaimEligibilityResult combined = activeCheckFuture.thenCombine(
                    coverageCheckFuture,
                    (active, remaining) -> {
                        boolean eligible = active && requestedAmount.compareTo(BigDecimal.ZERO) > 0
                                && requestedAmount.compareTo(remaining) <= 0;
                        String summary = eligible
                                ? "ELIGIBLE: Policy active and requested amount within INR " + remaining
                                : "INELIGIBLE: Active=" + active + ", Remaining=INR " + remaining;
                        long elapsed = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNs);
                        return new ClaimEligibilityResult(
                                policyNumber, active, remaining, eligible, summary, elapsed);
                    }
            ).join();

            long totalElapsed = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNs);
            return new ClaimEligibilityResult(
                    combined.policyNumber(),
                    combined.policyActiveOnIncidentDate(),
                    combined.remainingCoverage(),
                    combined.eligibleForClaimAmount(),
                    combined.summary(),
                    totalElapsed
            );
        } finally {
            pool.shutdown();
        }
    }

    /**
     * Dispatches bulk policyholder notifications in parallel using {@code CompletableFuture.allOf}
     * and recovers gracefully from individual channel failures using {@code exceptionally}.
     */
    public List<NotificationDeliveryResult> sendBulkNotificationsAsync(
            List<NotificationRequest> requests,
            long perMessageIoMs
    ) {
        Objects.requireNonNull(requests, "Notification requests cannot be null");
        if (requests.isEmpty()) {
            return List.of();
        }

        ExecutorService pool = Executors.newFixedThreadPool(Math.min(4, requests.size()));
        try {
            List<CompletableFuture<NotificationDeliveryResult>> futures = requests.stream()
                    .map(req -> CompletableFuture
                            .supplyAsync(() -> {
                                simulateIo(perMessageIoMs);
                                if (req.simulateFailure()) {
                                    throw new IllegalStateException("SMTP gateway timeout");
                                }
                                return new NotificationDeliveryResult(
                                        req.recipientEmail(),
                                        req.policyNumber(),
                                        true,
                                        "Delivered: " + req.message());
                            }, pool)
                            .exceptionally(ex -> new NotificationDeliveryResult(
                                    req.recipientEmail(),
                                    req.policyNumber(),
                                    false,
                                    "Queued for retry (" + ex.getMessage() + ")")))
                    .toList();

            return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new))
                    .thenApply(ignored -> futures.stream().map(CompletableFuture::join).toList())
                    .join();
        } finally {
            pool.shutdown();
        }
    }

    private void simulateIo(long delayMs) {
        if (delayMs <= 0) {
            return;
        }
        try {
            Thread.sleep(delayMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Async workflow interrupted", e);
        }
    }
}
