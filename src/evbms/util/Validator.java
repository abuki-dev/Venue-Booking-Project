package evbms.util;

import evbms.exception.ValidationException;
import java.time.LocalDate;
import java.util.regex.Pattern;

/**
 * Common input validation helpers for EVBMS entities and services.
 */
public final class Validator {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+?[0-9\\-\\s]{7,20}$");

    private Validator() {
    }

    /**
     * Ensures a string is non-null and non-blank.
     *
     * @param value     value to check
     * @param fieldName field name for error reporting
     * @return trimmed value
     */
    public static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(fieldName + " is required.");
        }
        return value.trim();
    }

    /**
     * Validates an email address.
     *
     * @param email email string
     * @return normalized email
     */
    public static String requireValidEmail(String email) {
        String trimmed = requireNonBlank(email, "Email");
        if (!EMAIL_PATTERN.matcher(trimmed).matches()) {
            throw new ValidationException("Invalid email format: " + trimmed);
        }
        return trimmed.toLowerCase();
    }

    /**
     * Validates a phone number.
     *
     * @param phone phone string
     * @return trimmed phone
     */
    public static String requireValidPhone(String phone) {
        String trimmed = requireNonBlank(phone, "Phone");
        if (!PHONE_PATTERN.matcher(trimmed).matches()) {
            throw new ValidationException("Invalid phone format: " + trimmed);
        }
        return trimmed;
    }

    /**
     * Validates password policy: at least 8 characters, containing at least one letter and one digit.
     *
     * @param password plain password
     */
    public static void requireValidPassword(String password) {
        if (password == null || password.length() < 8) {
            throw new ValidationException("Password must be at least 8 characters long.");
        }
        boolean hasLetter = false;
        boolean hasDigit = false;
        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);
            if (Character.isLetter(c)) {
                hasLetter = true;
            } else if (Character.isDigit(c)) {
                hasDigit = true;
            }
        }
        if (!hasLetter || !hasDigit) {
            throw new ValidationException("Password must contain at least one letter and one digit.");
        }
    }

    /**
     * Ensures an amount is strictly positive.
     *
     * @param amount    numeric amount
     * @param fieldName field name
     */
    public static void requirePositive(double amount, String fieldName) {
        if (amount <= 0) {
            throw new ValidationException(fieldName + " must be greater than 0.");
        }
    }

    /**
     * Ensures an amount is non-negative.
     *
     * @param amount    numeric amount
     * @param fieldName field name
     */
    public static void requireNonNegative(double amount, String fieldName) {
        if (amount < 0) {
            throw new ValidationException(fieldName + " must not be negative.");
        }
    }

    /**
     * Ensures an integer is strictly positive.
     *
     * @param value     integer value
     * @param fieldName field name
     */
    public static void requirePositiveInt(int value, String fieldName) {
        if (value <= 0) {
            throw new ValidationException(fieldName + " must be greater than 0.");
        }
    }

    /**
     * Ensures a date range is non-null and end >= start.
     *
     * @param start start date
     * @param end   end date
     */
    public static void requireValidDateRange(LocalDate start, LocalDate end) {
        if (start == null || end == null) {
            throw new ValidationException("Start date and end date are required.");
        }
        if (end.isBefore(start)) {
            throw new ValidationException("End date must not be before start date.");
        }
    }
}
