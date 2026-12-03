package com.insurance.claims.exception;

/**
 * Unchecked RBAC exception thrown when a non-authorized role (e.g., POLICYHOLDER or AGENT)
 * attempts to review, approve, reject, or settle an insurance claim.
 */
public class UnauthorizedOfficerActionException extends RuntimeException {

    public UnauthorizedOfficerActionException(String message) {
        super(message);
    }
}
