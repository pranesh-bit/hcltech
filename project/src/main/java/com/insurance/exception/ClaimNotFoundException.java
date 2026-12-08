package com.insurance.exception;

/**
 * Unchecked exception thrown when a referenced claim cannot be found.
 */
public class ClaimNotFoundException extends RuntimeException {

    public ClaimNotFoundException(String message) {
        super(message);
    }
}
