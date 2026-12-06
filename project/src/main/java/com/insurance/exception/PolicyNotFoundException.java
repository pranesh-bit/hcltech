package com.insurance.exception;

/**
 * Unchecked exception thrown when a referenced policy, quote, product, or customer is not found.
 */
public class PolicyNotFoundException extends RuntimeException {

    public PolicyNotFoundException(String message) {
        super(message);
    }
}
