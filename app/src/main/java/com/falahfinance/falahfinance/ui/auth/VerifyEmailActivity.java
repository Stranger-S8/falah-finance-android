package com.falahfinance.falahfinance.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.falahfinance.falahfinance.R;

public class VerifyEmailActivity extends AppCompatActivity {

    private AuthViewModel vm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_verify_email);

        vm = new ViewModelProvider(this).get(AuthViewModel.class);

        Button btnResend = findViewById(R.id.btnResend);
        Button btnIHaveVerified = findViewById(R.id.btnIHaveVerified);
        Button btnBackToLogin = findViewById(R.id.btnBackToLogin);

        vm.getAuthResult().observe(this, result -> {
            Toast.makeText(this, result.message, Toast.LENGTH_LONG).show();
            if (result.success && "Email verified.".equals(result.message)) {
                startActivity(new Intent(this, LoginActivity.class));
                finish();
            }
        });

        btnResend.setOnClickListener(v -> vm.resendVerificationEmail());

        btnIHaveVerified.setOnClickListener(v -> vm.refreshEmailVerificationStatus());

        btnBackToLogin.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }
}
