package com.insurance.service;

import com.insurance.model.Policy;
import com.insurance.repository.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Day 16 Integration — Asynchronous Claims & Notification Workflows:
 * Uses {@link CompletableFuture#supplyAsync}, {@code thenCombine}, {@code allOf},
 * and {@code exceptionally} for parallel claim eligibility checks and resilient bulk notifications.
 */
public class InsuranceAsyncWorkflowService {

    public record ClaimEligibilityResult(
            String policyNumber,
            boolean policyActiveOnIncidentDate,
            double remainingCoverage,
            boolean eligibleForClaimAmount,
            String summary,
            long elapsedMs
    ) {}

    public record NotificationRequest(
            String recipientEmail,
            String policyNumber,
            String message,
            boolean simulateFailure
    ) {}

    public record NotificationDeliveryResult(
            String recipientEmail,
            String policyNumber,
            boolean delivered,
            String statusDetail
    ) {}

    /**
     * Concurrently checks policy active status on the incident date and remaining coverage
     * using {@code CompletableFuture.thenCombine}.
     */
    public ClaimEligibilityResult checkClaimEligibilityAsync(
            Repository<Policy> policyRepository,
            String policyNumber,
            LocalDate incidentDate,
            double requestedAmount,
            long ioLatencyMs
    ) {
        Objects.requireNonNull(policyRepository, "Policy repository is required");
        Objects.requireNonNull(policyNumber, "Policy number is required");
        Objects.requireNonNull(incidentDate, "Incident date is required");

        long startNs = System.nanoTime();
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            CompletableFuture<Boolean> activeCheckFuture = CompletableFuture.supplyAsync(() -> {
                simulateIo(ioLatencyMs);
                return policyRepository.findById(policyNumber)
                        .map(p -> p.isActiveOn(incidentDate))
                        .orElse(false);
            }, pool);

            CompletableFuture<Double> coverageCheckFuture = CompletableFuture.supplyAsync(() -> {
                simulateIo(ioLatencyMs);
                return policyRepository.findById(policyNumber)
                        .map(Policy::getRemainingCoverage)
                        .orElse(0.0);
            }, pool);

            ClaimEligibilityResult combined = activeCheckFuture.thenCombine(
                    coverageCheckFuture,
                    (active, remaining) -> {
                        boolean eligible = active && requestedAmount > 0 && requestedAmount <= remaining;
                        String summary = eligible
                                ? String.format("ELIGIBLE: Policy active and requested amount within INR %.2f", remaining)
                                : String.format("INELIGIBLE: Active=%s, Remaining=INR %.2f", active, remaining);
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
