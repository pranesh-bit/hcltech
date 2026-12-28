package com.hcl.assignment8.exception;

/**
 * Thrown when attempting to register a student with an existing roll number.
 */
public class DuplicateStudentException extends RuntimeException {

    public DuplicateStudentException(String message) {
        super(message);
    }
}
