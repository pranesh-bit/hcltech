package com.insurance.api.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

public class PolicyNumberValidator implements ConstraintValidator<ValidPolicyNumber, String> {

    private static final Pattern POLICY_PATTERN = Pattern.compile("^POL-(HLT|MOT|LIF)-\\d{4,}$");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return true; // Let @NotBlank enforce null/blank separately
        }
        return POLICY_PATTERN.matcher(value.strip()).matches();
    }
}
