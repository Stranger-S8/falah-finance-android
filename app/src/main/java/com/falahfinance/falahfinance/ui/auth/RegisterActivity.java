package com.falahfinance.falahfinance.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.ComponentActivity;
import androidx.lifecycle.ViewModelProvider;

import com.falahfinance.falahfinance.R;
import com.falahfinance.falahfinance.utils.validators.EmailValidator;
import com.falahfinance.falahfinance.utils.validators.PasswordPolicy;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class RegisterActivity extends ComponentActivity {

    private AuthViewModel vm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        vm = new ViewModelProvider(this).get(AuthViewModel.class);

        TextInputLayout tilName = findViewById(R.id.tilName);
        TextInputLayout tilEmail = findViewById(R.id.tilEmail);
        TextInputLayout tilPassword = findViewById(R.id.tilPassword);

        TextInputEditText etName = findViewById(R.id.etName);
        TextInputEditText etEmail = findViewById(R.id.etEmail);
        TextInputEditText etPassword = findViewById(R.id.etPassword);

        MaterialButton btnRegister = findViewById(R.id.btnRegister);
        TextView tvGoLogin = findViewById(R.id.tvGoLogin);

        vm.getAuthResult().observe(this, result -> {
            // Always show message
            Toast.makeText(this, result.message, Toast.LENGTH_LONG).show();

            if (!result.success) return;

            // After register success -> go to VerifyEmailActivity (Step 13)
            // (AuthViewModel signs out after sending email, so user must verify then login.)
            if (result.message != null && result.message.toLowerCase().contains("verification email")) {
                startActivity(new Intent(this, VerifyEmailActivity.class));
                finish();
                return;
            }

            // Fallback: if you ever return other success messages, still go login
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });

        btnRegister.setOnClickListener(v -> {
            // Clear previous errors
            tilName.setError(null);
            tilEmail.setError(null);
            tilPassword.setError(null);

            String name = etName.getText() == null ? "" : etName.getText().toString().trim();
            String email = etEmail.getText() == null ? "" : etEmail.getText().toString().trim();
            String pass = etPassword.getText() == null ? "" : etPassword.getText().toString();

            boolean ok = true;

            if (name.isEmpty()) {
                tilName.setError("Name is required.");
                ok = false;
            }
            if (!EmailValidator.isValid(email)) {
                tilEmail.setError("Enter a valid email.");
                ok = false;
            }
            if (!PasswordPolicy.isStrongEnough(pass)) {
                tilPassword.setError(PasswordPolicy.ruleText());
                ok = false;
            }
            if (!ok) return;

            vm.registerWithProfile(name, email, pass);
        });

        tvGoLogin.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }
}
