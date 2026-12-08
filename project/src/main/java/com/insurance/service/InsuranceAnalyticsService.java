package com.insurance.service;

import com.insurance.model.ClaimStatus;
import com.insurance.model.InsuranceClaim;
import com.insurance.model.InsuranceProduct;
import com.insurance.model.Policy;
import com.insurance.model.PolicyStatus;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Day 14 & FR8 Integration — Portfolio & Claims Analytics Engine:
 * Computes executive KPIs using Java Streams & Collectors ({@code groupingBy}, {@code summingDouble},
 * {@code partitioningBy}, {@code averagingDouble}, {@code joining}) plus a sequential vs. parallel
 * stream actuarial scoring benchmark.
 */
public class InsuranceAnalyticsService {

    public record PolicyholderPortfolio(
            String customerId,
            String customerName,
            double totalAnnualPremium,
            long policyCount
    ) {}

    public record PortfolioAnalyticsReport(
            long totalPoliciesIssued,
            long activePoliciesCount,
            double totalPremiumsCollected,
            double totalClaimsSettled,
            double claimsRatioPercent,
            Map<String, Double> premiumsByCategory,
            Map<String, Double> settledClaimsByCategory,
            Map<Boolean, List<InsuranceClaim>> claimsPartitionedBySettled,
            double averageClaimRequestedAmount,
            String commaJoinedActiveProductNames
    ) {}

    public record ActuarialBenchmarkResult(
            int policyCount,
            int iterationsPerPolicy,
            double sequentialAvgMs,
            double parallelAvgMs,
            double speedupFactor,
            double sequentialChecksum,
            double parallelChecksum
    ) {}

    /**
     * FR8: Generates comprehensive portfolio & claims KPI report using Streams & Collectors.
     */
    public PortfolioAnalyticsReport generatePortfolioReport(
            List<Policy> policies,
            List<InsuranceClaim> claims,
            List<InsuranceProduct> products
    ) {
        Objects.requireNonNull(policies, "Policies list cannot be null");
        Objects.requireNonNull(claims, "Claims list cannot be null");
        Objects.requireNonNull(products, "Products list cannot be null");

        long totalPolicies = policies.size();
        long activePolicies = policies.stream()
                .filter(p -> PolicyStatus.ACTIVE.name().equalsIgnoreCase(p.getStatus()))
                .count();

        double totalPremiums = policies.stream()
                .filter(Policy::isPremiumPaid)
                .mapToDouble(Policy::getAnnualPremium)
                .sum();

        double totalSettled = claims.stream()
                .filter(c -> c.getStatus() == ClaimStatus.SETTLED)
                .mapToDouble(InsuranceClaim::getApprovedAmount)
                .sum();

        double claimsRatio = totalPremiums > 0.0 ? (totalSettled / totalPremiums) * 100.0 : 0.0;

        Map<String, Double> premiumsByCategory = computePremiumsByCategory(policies);
        Map<String, Double> settledByCategory = computeSettledClaimsByCategory(claims);
        Map<Boolean, List<InsuranceClaim>> partitionedClaims = partitionSettledVsOtherClaims(claims);
        double avgClaimAmount = computeAverageClaimAmount(claims);
        String joinedProducts = buildCommaJoinedProductList(products);

        return new PortfolioAnalyticsReport(
                totalPolicies,
                activePolicies,
                totalPremiums,
                totalSettled,
                claimsRatio,
                premiumsByCategory,
                settledByCategory,
                partitionedClaims,
                avgClaimAmount,
                joinedProducts
        );
    }

    public Map<String, Double> computePremiumsByCategory(List<Policy> policies) {
        Objects.requireNonNull(policies, "Policies list cannot be null");
        Map<String, Double> raw = policies.stream()
                .collect(Collectors.groupingBy(
                        Policy::getProductCategorySnapshot,
                        Collectors.summingDouble(Policy::getAnnualPremium)
                ));
        return sortDescendingByValue(raw);
    }

    public Map<String, Double> computeSettledClaimsByCategory(List<InsuranceClaim> claims) {
        Objects.requireNonNull(claims, "Claims list cannot be null");
        Map<String, Double> raw = claims.stream()
                .filter(c -> c.getStatus() == ClaimStatus.SETTLED)
                .collect(Collectors.groupingBy(
                        InsuranceClaim::getCategory,
                        Collectors.summingDouble(InsuranceClaim::getApprovedAmount)
                ));
        return sortDescendingByValue(raw);
    }

    public Map<Boolean, List<InsuranceClaim>> partitionSettledVsOtherClaims(List<InsuranceClaim> claims) {
        Objects.requireNonNull(claims, "Claims list cannot be null");
        return claims.stream()
                .collect(Collectors.partitioningBy(c -> c.getStatus() == ClaimStatus.SETTLED));
    }

    public double computeAverageClaimAmount(List<InsuranceClaim> claims) {
        Objects.requireNonNull(claims, "Claims list cannot be null");
        if (claims.isEmpty()) {
            return 0.0;
        }
        return claims.stream()
                .collect(Collectors.averagingDouble(InsuranceClaim::getClaimAmount));
    }

    public String buildCommaJoinedProductList(List<InsuranceProduct> products) {
        Objects.requireNonNull(products, "Products list cannot be null");
        return products.stream()
                .filter(InsuranceProduct::isActive)
                .map(InsuranceProduct::getName)
                .distinct()
                .sorted()
                .collect(Collectors.joining(", "));
    }

    public List<PolicyholderPortfolio> findTopPolicyholders(List<Policy> policies, int limit) {
        Objects.requireNonNull(policies, "Policies list cannot be null");
        if (limit <= 0) {
            throw new IllegalArgumentException("Limit must be positive");
        }
        return policies.stream()
                .collect(Collectors.groupingBy(p -> p.getPolicyholder().getId()))
                .entrySet().stream()
                .map(entry -> {
                    List<Policy> holderPolicies = entry.getValue();
                    String name = holderPolicies.get(0).getPolicyholder().getName();
                    double totalPremium = holderPolicies.stream()
                            .mapToDouble(Policy::getAnnualPremium)
                            .sum();
                    return new PolicyholderPortfolio(entry.getKey(), name, totalPremium, holderPolicies.size());
                })
                .sorted(Comparator.comparingDouble(PolicyholderPortfolio::totalAnnualPremium).reversed()
                        .thenComparing(PolicyholderPortfolio::customerId))
                .limit(limit)
                .toList();
    }

    /**
     * Pure CPU-heavy actuarial risk projection used to benchmark sequential vs. parallel streams.
     */
    public static double computePolicyActuarialScore(Policy policy, int iterations) {
        double base = policy.getAnnualPremium() * 0.001 + policy.getTotalCoverageAmount() * 0.00001;
        double acc = 0.0;
        for (int i = 1; i <= iterations; i++) {
            double angle = (base + i * 0.001) % Math.PI;
            acc += Math.sin(angle) * Math.cos(angle * 0.5) + Math.sqrt(base + (i & 31));
        }
        return acc / iterations;
    }

    public ActuarialBenchmarkResult benchmarkActuarialRiskScoring(
            List<Policy> policies,
            int iterationsPerPolicy,
            int warmupRuns,
            int measuredRuns
    ) {
        Objects.requireNonNull(policies, "Policies list cannot be null");
        if (iterationsPerPolicy <= 0 || warmupRuns < 0 || measuredRuns <= 0) {
            throw new IllegalArgumentException("Invalid benchmark parameters");
        }

        for (int w = 0; w < warmupRuns; w++) {
            policies.stream().mapToDouble(p -> computePolicyActuarialScore(p, iterationsPerPolicy)).sum();
            policies.parallelStream().mapToDouble(p -> computePolicyActuarialScore(p, iterationsPerPolicy)).sum();
        }

        double seqChecksum = 0.0;
        long seqNs = 0L;
        for (int r = 0; r < measuredRuns; r++) {
            long start = System.nanoTime();
            seqChecksum = policies.stream()
                    .mapToDouble(p -> computePolicyActuarialScore(p, iterationsPerPolicy))
                    .sum();
            seqNs += System.nanoTime() - start;
        }

        double parChecksum = 0.0;
        long parNs = 0L;
        for (int r = 0; r < measuredRuns; r++) {
            long start = System.nanoTime();
            parChecksum = policies.parallelStream()
                    .mapToDouble(p -> computePolicyActuarialScore(p, iterationsPerPolicy))
                    .sum();
            parNs += System.nanoTime() - start;
        }

        double seqAvgMs = (seqNs / (double) measuredRuns) / 1_000_000.0;
        double parAvgMs = (parNs / (double) measuredRuns) / 1_000_000.0;
        double speedup = parAvgMs > 0.0 ? seqAvgMs / parAvgMs : 0.0;

        return new ActuarialBenchmarkResult(
                policies.size(),
                iterationsPerPolicy,
                seqAvgMs,
                parAvgMs,
                speedup,
                seqChecksum,
                parChecksum
        );
    }

    private Map<String, Double> sortDescendingByValue(Map<String, Double> raw) {
        return raw.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (a, b) -> a,
                        LinkedHashMap::new
                ));
    }
}
