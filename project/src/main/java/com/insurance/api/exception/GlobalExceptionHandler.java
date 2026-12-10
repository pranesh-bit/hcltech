package com.insurance.api.exception;

import com.insurance.exception.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.time.Instant;
import java.util.List;

/**
 * Module 6 — Global Exception Handling returning RFC 7807 {@link ProblemDetail} responses.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    public record FieldValidationError(String field, String message) {}

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidationErrors(MethodArgumentNotValidException ex, HttpServletRequest request) {
        List<FieldValidationError> fieldErrors = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> new FieldValidationError(err.getField(), err.getDefaultMessage()))
                .toList();

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "Request validation failed");
        problem.setTitle("Validation Error");
        problem.setType(URI.create("https://insurance.api/errors/validation"));
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("timestamp", Instant.now());
        problem.setProperty("errors", fieldErrors);
        return problem;
    }

    @ExceptionHandler({PolicyNotFoundException.class, ClaimNotFoundException.class})
    public ProblemDetail handleNotFound(RuntimeException ex, HttpServletRequest request) {
        return buildProblem(HttpStatus.NOT_FOUND, "Resource Not Found", "not-found", ex.getMessage(), request);
    }

    @ExceptionHandler(DuplicateEntityException.class)
    public ProblemDetail handleConflict(DuplicateEntityException ex, HttpServletRequest request) {
        return buildProblem(HttpStatus.CONFLICT, "Duplicate Resource", "conflict", ex.getMessage(), request);
    }

    @ExceptionHandler(UnauthorizedOfficerActionException.class)
    public ProblemDetail handleForbidden(UnauthorizedOfficerActionException ex, HttpServletRequest request) {
        return buildProblem(HttpStatus.FORBIDDEN, "Forbidden Action", "forbidden", ex.getMessage(), request);
    }

    @ExceptionHandler({
            CoverageLimitExceededException.class,
            InvalidClaimStatusTransitionException.class,
            IllegalArgumentException.class
    })
    public ProblemDetail handleUnprocessableBusinessRule(Exception ex, HttpServletRequest request) {
        return buildProblem(
                HttpStatus.UNPROCESSABLE_ENTITY,
                "Business Rule Violation",
                "business-rule-violation",
                ex.getMessage(),
                request
        );
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex, HttpServletRequest request) {
        return buildProblem(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Internal Server Error",
                "internal-error",
                "An unexpected error occurred while processing the request",
                request
        );
    }

    private ProblemDetail buildProblem(
            HttpStatus status,
            String title,
            String slug,
            String detail,
            HttpServletRequest request
    ) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        problem.setType(URI.create("https://insurance.api/errors/" + slug));
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }
}
