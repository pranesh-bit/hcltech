package com.assessment2.student.exception;

/**
 * Custom runtime exception thrown when a requested student record cannot be found.
 */
public class StudentNotFoundException extends RuntimeException {

    public StudentNotFoundException(String message) {
        super(message);
    }
}
