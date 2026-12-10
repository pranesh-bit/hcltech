package com.insurance.api.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Module 6 — Custom Bean Validation constraint verifying insurance policy number format
 * (e.g., {@code POL-HLT-1001}, {@code POL-MOT-1002}, {@code POL-LIF-1003}).
 */
@Documented
@Constraint(validatedBy = PolicyNumberValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidPolicyNumber {

    String message() default "Policy number must match POL-(HLT|MOT|LIF)-<digits>";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
