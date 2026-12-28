package com.hcl.assignment8.exception;

/**
 * Thrown when a requested student ID does not exist.
 */
public class StudentNotFoundException extends RuntimeException {

    public StudentNotFoundException(String message) {
        super(message);
    }
}
