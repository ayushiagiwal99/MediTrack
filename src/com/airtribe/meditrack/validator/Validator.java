package com.airtribe.meditrack.validator;

import com.airtribe.meditrack.constant.Constants;
import com.airtribe.meditrack.exception.InvalidDataException;

import java.time.LocalDateTime;
import java.util.regex.Pattern;

// todo
public final class Validator {

    private static final Pattern PHONE_PATTERN = Pattern.compile("^[+]?[0-9\\s-]{7,15}$");

    public static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidDataException(fieldName + " must not be null or blank");
        }
        return value.trim();
    }

    public static int requireValidAge(int age) {
        if (age < Constants.MIN_AGE || age > Constants.MAX_AGE) {
            throw new InvalidDataException(
                    String.format("Age must be between %d and %d, got: %d", Constants.MIN_AGE, Constants.MAX_AGE, age)
            );
        }
        return age;
    }

    public static String requireValidPhone(String phone) {
        String cleaned = requireNonBlank(phone, "Phone number");
        if (!PHONE_PATTERN.matcher(cleaned).matches()) {
            throw new InvalidDataException("Invalid phone number format: '" + phone + "'");
        }
        return cleaned;
    }

    public static double requireNonNegative(double value, String fieldName) {
        if (Double.isNaN(value) || Double.isInfinite(value) || value < 0.0) {
            throw new InvalidDataException(fieldName + " must be a non-negative number, got: " + value);
        }
        return value;
    }

    public static double requirePositive(double value, String fieldName) {
        if (Double.isNaN(value) || Double.isInfinite(value) || value <= 0.0) {
            throw new InvalidDataException(fieldName + " must be greater than zero, got: " + value);
        }
        return value;
    }

    public static LocalDateTime requireFutureOrPresent(LocalDateTime dateTime, String fieldName) {
        if (dateTime == null) {
            throw new InvalidDataException(fieldName + " must not be null");
        }
        if (dateTime.isBefore(LocalDateTime.now())) {
            throw new InvalidDataException(fieldName + " cannot be in the past: " + dateTime);
        }
        return dateTime;
    }
}