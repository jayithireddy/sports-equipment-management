package com.sportsequip.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Checks user input before it is written to the database.
 * Every method returns a ValidationResult so the calling form can
 * show a clear error message instead of the raw exception.
 */
public class Validator {

    public static ValidationResult checkNotEmpty(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            return new ValidationResult(false, fieldName + " cannot be empty");
        }
        return new ValidationResult(true, "");
    }

    public static ValidationResult checkPositiveInteger(String value, String fieldName) {
        try {
            int number = Integer.parseInt(value.trim());
            if (number <= 0) {
                return new ValidationResult(false, fieldName + " must be a positive number");
            }
            return new ValidationResult(true, "");
        } catch (NumberFormatException e) {
            return new ValidationResult(false, fieldName + " must be a whole number");
        }
    }

    public static ValidationResult checkStringLength(String value, String fieldName, int maxLength) {
        if (value != null && value.length() > maxLength) {
            return new ValidationResult(false, fieldName + " cannot be longer than " + maxLength + " characters");
        }
        return new ValidationResult(true, "");
    }

    public static ValidationResult checkValidDate(String value, String fieldName) {
        try {
            LocalDate.parse(value.trim(), DateTimeFormatter.ISO_LOCAL_DATE);
            return new ValidationResult(true, "");
        } catch (DateTimeParseException e) {
            return new ValidationResult(false, fieldName + " must be a valid date (yyyy-mm-dd)");
        }
    }

    public static ValidationResult checkFutureDate(String value, String fieldName) {
        try {
            LocalDate date = LocalDate.parse(value.trim(), DateTimeFormatter.ISO_LOCAL_DATE);
            if (!date.isAfter(LocalDate.now())) {
                return new ValidationResult(false, fieldName + " must be a future date");
            }
            return new ValidationResult(true, "");
        } catch (DateTimeParseException e) {
            return new ValidationResult(false, fieldName + " must be a valid date (yyyy-mm-dd)");
        }
    }

    public static ValidationResult checkAlphanumeric(String value, String fieldName) {
        if (value == null || !value.matches("^[a-zA-Z0-9 ]+$")) {
            return new ValidationResult(false, fieldName + " can only contain letters and numbers");
        }
        return new ValidationResult(true, "");
    }
}
