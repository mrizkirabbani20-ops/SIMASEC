package com.mycompany.simasec.Utils;

import java.util.regex.Pattern;

/**
 * Utilitas validasi input form.
 */
public final class ValidationUtil {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[0-9+\\-\\s]{8,20}$");

    private ValidationUtil() {
    }

    public static boolean isBlank(String val) {
        return val == null || val.trim().isEmpty();
    }

    public static String safeTrim(String val) {
        return val == null ? "" : val.trim();
    }

    public static boolean isValidEmail(String email) {
        return !isBlank(email) && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidPhone(String phone) {
        return !isBlank(phone) && PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    public static Double parseDoubleOrNull(String val) {
        if (isBlank(val)) {
            return null;
        }
        try {
            return Double.parseDouble(val.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static Integer parseIntOrNull(String val) {
        if (isBlank(val)) {
            return null;
        }
        try {
            return Integer.parseInt(val.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
