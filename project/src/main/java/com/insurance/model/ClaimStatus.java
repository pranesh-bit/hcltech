package com.insurance.model;

import java.util.EnumSet;
import java.util.Set;

/**
 * ClaimStatus
 *
 * MVP Workflow State Machine for Insurance Claims Processing:
 * SUBMITTED -> UNDER_REVIEW -> APPROVED / REJECTED -> SETTLED.
 */
public enum ClaimStatus {
    SUBMITTED,
    UNDER_REVIEW,
    APPROVED,
    REJECTED,
    SETTLED;

    /**
     * Enforces valid workflow transitions.
     * Prevents bypassing stages or regressing from terminal states.
     */
    public boolean canTransitionTo(ClaimStatus target) {
        if (target == null) return false;
        if (this == target) return true; // Idempotent

        return switch (this) {
            case SUBMITTED -> target == UNDER_REVIEW || target == REJECTED;
            case UNDER_REVIEW -> target == APPROVED || target == REJECTED;
            case APPROVED -> target == SETTLED;
            case REJECTED, SETTLED -> false;
        };
    }

    public static Set<ClaimStatus> getActiveStatuses() {
        return EnumSet.of(SUBMITTED, UNDER_REVIEW);
    }

    public static Set<ClaimStatus> getDecidedStatuses() {
        return EnumSet.of(APPROVED, REJECTED, SETTLED);
    }
}
