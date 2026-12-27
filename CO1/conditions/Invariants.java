package CO1.conditions;

import java.util.Collection;

/**
 * Gatekeeper utility enforcing single-field, multi-field, and temporal invariants
 * inside constructors and state transitions.
 *
 * CO1 Principle: Objects hold their shape because construction rejects illegal
 * values before an instance can ever exist.
 */
public final class Invariants {

    private Invariants() {
        // Static utility class; prevent instantiation.
    }

    public static <T> T requireNonNull(T value, String fieldName) {
        if (value == null) {
            throw new DomainException(fieldName + " must not be null.");
        }
        return value;
    }

    public static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new DomainException(fieldName + " must not be blank.");
        }
        return value.trim();
    }

    public static int requirePositive(int value, String fieldName) {
        if (value <= 0) {
            throw new DomainException(fieldName + " must be greater than zero, got: " + value);
        }
        return value;
    }

    public static long requireNonNegative(long value, String fieldName) {
        if (value < 0L) {
            throw new DomainException(fieldName + " must not be negative, got: " + value);
        }
        return value;
    }

    public static double requirePositive(double value, String fieldName) {
        if (Double.isNaN(value) || Double.isInfinite(value) || value <= 0.0) {
            throw new DomainException(fieldName + " must be a finite positive number, got: " + value);
        }
        return value;
    }

    public static double requireNonNegative(double value, String fieldName) {
        if (Double.isNaN(value) || Double.isInfinite(value) || value < 0.0) {
            throw new DomainException(fieldName + " must be a finite non-negative number, got: " + value);
        }
        return value;
    }

    public static int requireRange(int value, int min, int max, String fieldName) {
        if (value < min || value > max) {
            throw new DomainException(
                fieldName + " must be between " + min + " and " + max + ", got: " + value
            );
        }
        return value;
    }

    public static double requireRange(double value, double min, double max, String fieldName) {
        if (Double.isNaN(value) || value < min || value > max) {
            throw new DomainException(
                fieldName + " must be between " + min + " and " + max + ", got: " + value
            );
        }
        return value;
    }

    public static <T> Collection<T> requireNonEmpty(Collection<T> values, String fieldName) {
        requireNonNull(values, fieldName);
        if (values.isEmpty()) {
            throw new DomainException(fieldName + " must contain at least one element.");
        }
        return values;
    }

    public static void check(boolean condition, String message) {
        if (!condition) {
            throw new DomainException(message);
        }
    }
}
