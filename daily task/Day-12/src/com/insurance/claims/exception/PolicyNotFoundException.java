package com.insurance.claims.exception;

/**
 * Unchecked exception thrown when a referenced policy, quote, product, customer, or claim cannot be found.
 */
public class PolicyNotFoundException extends RuntimeException {

    public PolicyNotFoundException(String message) {
        super(message);
    }
}
