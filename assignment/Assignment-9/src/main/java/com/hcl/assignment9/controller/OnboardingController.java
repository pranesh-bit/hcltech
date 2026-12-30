package com.hcl.assignment9.controller;

import com.hcl.assignment9.service.OnboardingService;
import com.hcl.assignment9.service.OnboardingService.AccountResult;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@RestController
@RequestMapping("/api/v1/accounts")
public class OnboardingController {

    private final OnboardingService onboardingService;

    public OnboardingController(OnboardingService onboardingService) {
        this.onboardingService = onboardingService;
    }

    public record RegisterPayload(
            @NotBlank(message = "Username is required")
            String username,

            @NotBlank(message = "Password is required")
            @Size(min = 6, message = "Password must be at least 6 characters")
            String password
    ) {}

    @PostMapping
    public ResponseEntity<AccountResult> register(
            @Valid @RequestBody RegisterPayload payload,
            @RequestParam(defaultValue = "false") boolean failService
    ) {
        AccountResult created = onboardingService.register(payload.username(), payload.password(), failService);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @RestControllerAdvice
    static class SanitizedErrorLoggerAdvice {

        private static final Logger log = LoggerFactory.getLogger(SanitizedErrorLoggerAdvice.class);

        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
            List<String> failedFields = ex.getBindingResult().getFieldErrors().stream()
                    .map(FieldError::getField)
                    .toList();
            // Log ONLY field names at WARN — never rejected field values (which may contain passwords/PII)
            log.warn("Validation failed on fields={}", failedFields);
            ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Validation failed");
            detail.setProperty("failedFields", failedFields);
            return detail;
        }

        @ExceptionHandler(IllegalArgumentException.class)
        public ProblemDetail handleBusinessValidation(IllegalArgumentException ex) {
            log.warn("Business validation rejected request: {}", ex.getMessage());
            return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        }

        @ExceptionHandler(IllegalStateException.class)
        public ProblemDetail handleServiceFailure(IllegalStateException ex) {
            log.error("Service failure encountered during request processing", ex);
            return ProblemDetail.forStatusAndDetail(
                    HttpStatus.INTERNAL_SERVER_ERROR, "Internal service error");
        }
    }
}
