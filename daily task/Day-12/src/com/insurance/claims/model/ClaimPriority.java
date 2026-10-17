package com.insurance.claims.model;

/**
 * Review priority tiers for ordering Claims Officer verification queues.
 */
public enum ClaimPriority {
    URGENT(1),
    HIGH(2),
    NORMAL(3),
    LOW(4);

    private final int rank;

    ClaimPriority(int rank) {
        this.rank = rank;
    }

    public int getRank() {
        return rank;
    }
}
