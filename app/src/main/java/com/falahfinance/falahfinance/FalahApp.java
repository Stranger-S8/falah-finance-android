package com.falahfinance.falahfinance;

import android.app.Application;

import com.google.firebase.FirebaseApp;

public class FalahApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();

        // Apply saved light/dark mode for the whole app process
        ThemeManager.applySavedTheme(this);

        // Keep Firebase initialization
        FirebaseApp.initializeApp(this);
    }
}
