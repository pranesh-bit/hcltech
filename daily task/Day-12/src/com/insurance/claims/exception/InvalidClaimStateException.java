package com.insurance.claims.exception;

/**
 * Unchecked exception thrown when an operation violates quote, policy, claim, or settlement rules
 * (e.g., incident date outside policy validity, missing rejection reason, or settling a rejected claim).
 */
public class InvalidClaimStateException extends RuntimeException {

    public InvalidClaimStateException(String message) {
        super(message);
    }
}
