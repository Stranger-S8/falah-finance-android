package com.falahfinance.falahfinance.data.remote.client;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public final class AuthTokenProvider {

    private AuthTokenProvider() {}

    // Blocking accessor used by interceptor (simple version).
    // Later we can add caching/refresh.
    public static String unsafeGetIdToken() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return null;

        try {
            // getIdToken(false) returns cached token if valid
            return user.getIdToken(false).getResult().getToken();
        } catch (Exception e) {
            return null;
        }
    }
}
