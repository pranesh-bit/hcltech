package com.insurance.exception;

import com.insurance.model.ClaimStatus;

/**
 * Unchecked exception thrown when a claim workflow state transition
 * violates the approved {@link ClaimStatus} state machine.
 */
public class InvalidClaimStatusTransitionException extends RuntimeException {

    private final ClaimStatus currentStatus;
    private final ClaimStatus targetStatus;

    public InvalidClaimStatusTransitionException(String message) {
        super(message);
        this.currentStatus = null;
        this.targetStatus = null;
    }

    public InvalidClaimStatusTransitionException(
            String message,
            ClaimStatus currentStatus,
            ClaimStatus targetStatus
    ) {
        super(message);
        this.currentStatus = currentStatus;
        this.targetStatus = targetStatus;
    }

    public ClaimStatus getCurrentStatus() {
        return currentStatus;
    }

    public ClaimStatus getTargetStatus() {
        return targetStatus;
    }
}
