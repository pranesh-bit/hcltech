package com.insurance.exception;

/**
 * Thrown when an API operation violates an insurance domain business rule.
 */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
