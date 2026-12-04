package com.schoolmanagement.app.utils;

/**
 * Simple input validation helper methods used by form activities.
 */
public final class ValidationUtils {

    private ValidationUtils() {
    }

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static boolean isValidAdmissionNumber(String admissionNumber) {
        return !isBlank(admissionNumber) && admissionNumber.trim().length() >= 3;
    }

    public static boolean isValidPhoneNumber(String phoneNumber) {
        return !isBlank(phoneNumber) && phoneNumber.trim().length() >= 7;
    }
}
