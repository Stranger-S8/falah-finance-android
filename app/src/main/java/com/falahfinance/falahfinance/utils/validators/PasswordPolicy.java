package com.falahfinance.falahfinance.utils.validators;

public final class PasswordPolicy {
    private PasswordPolicy() {}

    public static boolean isStrongEnough(String password) {
        if (password == null) return false;
        // Firebase minimum is 6 chars; we enforce 8+ for better security UX.
        return password.length() >= 8;
    }

    public static String ruleText() {
        return "Password must be at least 8 characters.";
    }
}
