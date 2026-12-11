package com.airtribe.meditrack.validator;

import com.airtribe.meditrack.constant.Constants;
import com.airtribe.meditrack.exception.InvalidDataException;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.regex.Pattern;

public final class Validator {

    private static final Pattern PHONE_PATTERN = Pattern.compile("^[+]?[0-9\\s-]{7,15}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Set<String> VALID_BLOOD_GROUPS = Set.of(
            "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"
    );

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

    public static String requireValidEmail(String email) {
        String cleaned = requireNonBlank(email, "Email");
        if (!EMAIL_PATTERN.matcher(cleaned).matches()) {
            throw new InvalidDataException("Invalid email format: '" + email + "'");
        }
        return cleaned;
    }

    public static String requireValidBloodGroup(String bloodGroup) {
        String cleaned = requireNonBlank(bloodGroup, "Blood group").toUpperCase();
        if (!VALID_BLOOD_GROUPS.contains(cleaned)) {
            throw new InvalidDataException("Invalid blood group: '" + bloodGroup + "'");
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