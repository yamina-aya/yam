package com.yaminaaya.crowdfunding.util;

import java.util.regex.Pattern;

public final class InputValidator {
    public static final String REGISTRATION_ROLE_OWNER = "OWNER";
    public static final String REGISTRATION_ROLE_SPONSOR = "SPONSOR";

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^(?=.{1,120}$)(?!.*\\.\\.)[A-Za-z0-9](?:[A-Za-z0-9._%+\\-]{0,62}[A-Za-z0-9])?@[A-Za-z0-9](?:[A-Za-z0-9\\-]{0,61}[A-Za-z0-9])?(?:\\.[A-Za-z]{2,63})+$");
    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^[0-9]{7,20}$");

    private InputValidator() {
    }

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static boolean isValidUsername(String value) {
        return !isBlank(value) && value.length() >= 3 && value.length() <= 50;
    }

    public static boolean isValidName(String value) {
        return !isBlank(value) && value.length() <= 80;
    }

    public static boolean isValidEmail(String value) {
        return !isBlank(value) && value.length() <= 120 && EMAIL_PATTERN.matcher(value).matches();
    }

    public static boolean isValidRegistrationRole(String value) {
        return REGISTRATION_ROLE_OWNER.equals(value) || REGISTRATION_ROLE_SPONSOR.equals(value);
    }

    public static boolean isValidPhone(String value) {
        return isBlank(value) || PHONE_PATTERN.matcher(value).matches();
    }

    public static boolean isValidAddress(String value) {
        return isBlank(value) || value.length() <= 255;
    }

    public static boolean isValidBio(String value) {
        return isBlank(value) || value.length() <= 2000;
    }

    public static boolean isValidPhotoPath(String value) {
        if (isBlank(value)) {
            return true;
        }
        if (value.length() > 255) {
            return false;
        }
        return !value.contains("..") && !value.contains("\0");
    }

    public static boolean isStrongPassword(String value) {
        if (isBlank(value) || value.length() < 10 || value.length() > 128) {
            return false;
        }

        boolean hasUpper = false;
        boolean hasLower = false;
        boolean hasDigit = false;
        boolean hasSymbol = false;

        for (char ch : value.toCharArray()) {
            if (Character.isUpperCase(ch)) {
                hasUpper = true;
            } else if (Character.isLowerCase(ch)) {
                hasLower = true;
            } else if (Character.isDigit(ch)) {
                hasDigit = true;
            } else {
                hasSymbol = true;
            }
        }

        return hasUpper && hasLower && hasDigit && hasSymbol;
    }
}
