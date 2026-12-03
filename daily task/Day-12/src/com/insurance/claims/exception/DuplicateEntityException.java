package com.insurance.claims.exception;

/**
 * Unchecked exception thrown when attempting to violate uniqueness constraints
 * (e.g., issuing multiple policies for a single quote or settling a claim twice).
 */
public class DuplicateEntityException extends RuntimeException {

    public DuplicateEntityException(String message) {
        super(message);
    }
}
