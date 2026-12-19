package com.hcl.day30.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

public class IsbnValidator implements ConstraintValidator<ValidIsbn, String> {

    private static final Pattern ISBN_10_OR_13 = Pattern.compile("^(?:\\d{9}[\\dX]|97[89]\\d{10})$");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return true; // Let @NotBlank handle null/empty checks separately
        }
        String normalized = value.replace("-", "").replace(" ", "").toUpperCase();
        return ISBN_10_OR_13.matcher(normalized).matches();
    }
}
