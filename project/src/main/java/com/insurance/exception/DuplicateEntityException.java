package com.insurance.exception;

/**
 * Unchecked exception thrown when an operation attempts to create a duplicate
 * unique reference (policy number, claim reference, quote-to-policy issuance, or settlement).
 */
public class DuplicateEntityException extends RuntimeException {

    public DuplicateEntityException(String message) {
        super(message);
    }
}
