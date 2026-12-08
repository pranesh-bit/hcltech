package com.insurance.exception;

/**
 * Unchecked exception thrown when a non-privileged user attempts to adjudicate or settle a claim.
 */
public class UnauthorizedOfficerActionException extends RuntimeException {

    public UnauthorizedOfficerActionException(String message) {
        super(message);
    }
}
