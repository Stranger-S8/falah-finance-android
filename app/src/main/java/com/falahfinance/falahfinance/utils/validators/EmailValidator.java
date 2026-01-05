package com.falahfinance.falahfinance.utils.validators;

import android.text.TextUtils;
import android.util.Patterns;

public final class EmailValidator {
    private EmailValidator() {}

    public static boolean isValid(String email) {
        return !TextUtils.isEmpty(email) && Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }
}
