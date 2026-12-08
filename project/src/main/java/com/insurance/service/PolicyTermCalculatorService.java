package com.insurance.service;

import com.insurance.exception.PolicyNotFoundException;
import com.insurance.model.Policy;
import com.insurance.repository.Repository;

import java.time.Duration;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import java.util.Optional;

/**
 * Day 15 Integration — Policy Term Calculator ({@code java.time} & {@code Optional} Lookup):
 * Evaluates policy expiry, remaining days, renewal grace windows, IST <-> UTC conversions,
 * and null-safe {@link Optional} policy lookups with {@code orElseThrow}.
 */
public class PolicyTermCalculatorService {

    public static final ZoneId IST_ZONE = ZoneId.of("Asia/Kolkata");
    public static final ZoneId UTC_ZONE = ZoneOffset.UTC;
    public static final long EXPIRING_SOON_THRESHOLD_DAYS = 15L;
    public static final long DEFAULT_GRACE_PERIOD_DAYS = 14L;

    public enum RenewalStatus {
        ACTIVE,
        EXPIRING_SOON,
        IN_GRACE_PERIOD,
        EXPIRED
    }

    public record PolicyTermSummary(
            String policyNumber,
            ZonedDateTime expiryIst,
            ZonedDateTime expiryUtc,
            ZonedDateTime graceEndIst,
            long daysRemaining,
            long graceDaysRemaining,
            RenewalStatus renewalStatus
    ) {}

    public ZonedDateTime computeExpiryIst(Policy policy) {
        Objects.requireNonNull(policy, "Policy must not be null");
        return policy.getEndDate().atTime(23, 59).atZone(IST_ZONE);
    }

    public ZonedDateTime computeGraceEndIst(Policy policy, long graceDays) {
        if (graceDays < 0) {
            throw new IllegalArgumentException("Grace period days cannot be negative");
        }
        return computeExpiryIst(policy).plusDays(graceDays);
    }

    public long computeDaysRemaining(Policy policy, ZonedDateTime asOf) {
        Objects.requireNonNull(asOf, "Reference timestamp must not be null");
        ZonedDateTime asOfIst = toIst(asOf);
        ZonedDateTime expiryIst = computeExpiryIst(policy);
        return ChronoUnit.DAYS.between(asOfIst.toLocalDate(), expiryIst.toLocalDate());
    }

    public Duration computeExactDurationRemaining(Policy policy, ZonedDateTime asOf) {
        Objects.requireNonNull(asOf, "Reference timestamp must not be null");
        return Duration.between(toIst(asOf), computeExpiryIst(policy));
    }

    public long computeGraceDaysRemaining(Policy policy, ZonedDateTime asOf, long graceDays) {
        Objects.requireNonNull(asOf, "Reference timestamp must not be null");
        ZonedDateTime asOfIst = toIst(asOf);
        ZonedDateTime expiryIst = computeExpiryIst(policy);
        ZonedDateTime graceEndIst = computeGraceEndIst(policy, graceDays);

        if (!asOfIst.isAfter(expiryIst)) {
            return graceDays;
        }
        if (asOfIst.isAfter(graceEndIst)) {
            return 0L;
        }
        return Math.max(0L, ChronoUnit.DAYS.between(asOfIst.toLocalDate(), graceEndIst.toLocalDate()));
    }

    public RenewalStatus resolveRenewalStatus(Policy policy, ZonedDateTime asOf, long graceDays) {
        Objects.requireNonNull(asOf, "Reference timestamp must not be null");
        ZonedDateTime asOfIst = toIst(asOf);
        ZonedDateTime expiryIst = computeExpiryIst(policy);
        ZonedDateTime graceEndIst = computeGraceEndIst(policy, graceDays);

        if (asOfIst.isAfter(graceEndIst)) {
            return RenewalStatus.EXPIRED;
        }
        if (asOfIst.isAfter(expiryIst)) {
            return RenewalStatus.IN_GRACE_PERIOD;
        }
        long daysRemaining = computeDaysRemaining(policy, asOfIst);
        if (daysRemaining <= EXPIRING_SOON_THRESHOLD_DAYS) {
            return RenewalStatus.EXPIRING_SOON;
        }
        return RenewalStatus.ACTIVE;
    }

    public PolicyTermSummary summarize(Policy policy, ZonedDateTime asOf) {
        Objects.requireNonNull(policy, "Policy must not be null");
        Objects.requireNonNull(asOf, "Reference timestamp must not be null");
        ZonedDateTime expiryIst = computeExpiryIst(policy);
        ZonedDateTime graceEndIst = computeGraceEndIst(policy, DEFAULT_GRACE_PERIOD_DAYS);
        return new PolicyTermSummary(
                policy.getPolicyNumber(),
                expiryIst,
                toUtc(expiryIst),
                graceEndIst,
                computeDaysRemaining(policy, asOf),
                computeGraceDaysRemaining(policy, asOf, DEFAULT_GRACE_PERIOD_DAYS),
                resolveRenewalStatus(policy, asOf, DEFAULT_GRACE_PERIOD_DAYS)
        );
    }

    public ZonedDateTime toUtc(ZonedDateTime dateTime) {
        Objects.requireNonNull(dateTime, "Timestamp must not be null");
        return dateTime.withZoneSameInstant(UTC_ZONE);
    }

    public ZonedDateTime toIst(ZonedDateTime dateTime) {
        Objects.requireNonNull(dateTime, "Timestamp must not be null");
        return dateTime.withZoneSameInstant(IST_ZONE);
    }

    public Optional<Policy> findPolicyByNumber(Repository<Policy> policyRepository, String policyNumber) {
        Objects.requireNonNull(policyRepository, "Policy repository must not be null");
        if (policyNumber == null || policyNumber.isBlank()) {
            return Optional.empty();
        }
        return policyRepository.findById(policyNumber.strip());
    }

    public Policy getPolicyOrThrow(Repository<Policy> policyRepository, String policyNumber) {
        return findPolicyByNumber(policyRepository, policyNumber)
                .orElseThrow(() -> new PolicyNotFoundException("Policy not found: " + policyNumber));
    }
}
