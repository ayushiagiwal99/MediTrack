package com.airtribe.meditrack.util;

import com.airtribe.meditrack.constant.Constants;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.validator.Validator;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public final class DateUtil {

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern(Constants.DATE_TIME_FORMAT);

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private DateUtil() {
        throw new AssertionError("DateUtil should not be instantiated");
    }

    public static LocalDateTime parseDateTime(String dateTimeStr) {
        String cleanValue = Validator.requireNonBlank(dateTimeStr, "Date and time");
        try {
            return LocalDateTime.parse(cleanValue, DATE_TIME_FORMATTER);
        } catch (DateTimeParseException ex) {
            throw new InvalidDataException(
                    "Invalid date/time '" + dateTimeStr + "'. Expected format: " + Constants.DATE_TIME_FORMAT
            );
        }
    }

    public static String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) {
            throw new InvalidDataException("Date and time must not be null");
        }
        return dateTime.format(DATE_TIME_FORMATTER);
    }

    public static LocalDate parseDate(String dateStr) {
        String cleanValue = Validator.requireNonBlank(dateStr, "Date");
        try {
            return LocalDate.parse(cleanValue, DATE_FORMATTER);
        } catch (DateTimeParseException ex) {
            throw new InvalidDataException(
                    "Invalid date '" + dateStr + "'. Expected format: yyyy-MM-dd"
            );
        }
    }

    public static String formatDate(LocalDate date) {
        if (date == null) {
            throw new InvalidDataException("Date must not be null");
        }
        return date.format(DATE_FORMATTER);
    }
}