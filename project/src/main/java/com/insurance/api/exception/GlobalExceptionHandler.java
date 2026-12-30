package com.insurance.api.exception;

import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.insurance.exception.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.net.URI;
import java.time.Instant;
import java.util.Arrays;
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

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleUnreadableBody(HttpMessageNotReadableException ex, HttpServletRequest request) {
        String detail = "Malformed JSON request body or invalid field format";
        if (ex.getCause() instanceof InvalidFormatException invalidFormat && invalidFormat.getTargetType().isEnum()) {
            String fieldName = invalidFormat.getPath().isEmpty()
                    ? "value"
                    : invalidFormat.getPath().get(invalidFormat.getPath().size() - 1).getFieldName();
            detail = String.format("Invalid value '%s' for '%s'. Allowed values: %s",
                    invalidFormat.getValue(),
                    fieldName,
                    Arrays.toString(invalidFormat.getTargetType().getEnumConstants()));
        }
        return buildProblem(HttpStatus.BAD_REQUEST, "Invalid Request Body", "bad-request", detail, request);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleTypeMismatch(MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        String detail = String.format("Invalid value '%s' for parameter '%s'", ex.getValue(), ex.getName());
        return buildProblem(HttpStatus.BAD_REQUEST, "Invalid Parameter", "bad-request", detail, request);
    }

    @ExceptionHandler({PolicyNotFoundException.class, ClaimNotFoundException.class})
    public ProblemDetail handleNotFound(RuntimeException ex, HttpServletRequest request) {
        return buildProblem(HttpStatus.NOT_FOUND, "Resource Not Found", "not-found", ex.getMessage(), request);
    }

    @ExceptionHandler({DuplicateEntityException.class, DataIntegrityViolationException.class})
    public ProblemDetail handleConflict(Exception ex, HttpServletRequest request) {
        String message = ex instanceof DataIntegrityViolationException
                ? "Database constraint violation: duplicate or referenced record"
                : ex.getMessage();
        return buildProblem(HttpStatus.CONFLICT, "Duplicate Resource", "conflict", message, request);
    }

    @ExceptionHandler({InvalidTokenException.class, AuthenticationException.class})
    public ProblemDetail handleUnauthorized(RuntimeException ex, HttpServletRequest request) {
        String message = ex instanceof InvalidTokenException
                ? ex.getMessage()
                : "Invalid authentication credentials";
        return buildProblem(HttpStatus.UNAUTHORIZED, "Unauthorized", "unauthorized", message, request);
    }

    @ExceptionHandler({UnauthorizedOfficerActionException.class, AccessDeniedException.class})
    public ProblemDetail handleForbidden(RuntimeException ex, HttpServletRequest request) {
        return buildProblem(HttpStatus.FORBIDDEN, "Forbidden Action", "forbidden", ex.getMessage(), request);
    }

    @ExceptionHandler({
            BusinessRuleException.class,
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
