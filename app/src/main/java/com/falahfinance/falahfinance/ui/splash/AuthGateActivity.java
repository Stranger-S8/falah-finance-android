package com.falahfinance.falahfinance.ui.splash;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.ComponentActivity;

import com.falahfinance.falahfinance.MainActivity;
import com.falahfinance.falahfinance.ui.auth.LoginActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class AuthGateActivity extends ComponentActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            startActivity(new Intent(this, MainActivity.class));
        } else {
            startActivity(new Intent(this, LoginActivity.class));
        }
        finish();
    }
}
