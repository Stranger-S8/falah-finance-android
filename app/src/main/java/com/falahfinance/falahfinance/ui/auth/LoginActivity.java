package com.falahfinance.falahfinance.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.ComponentActivity;
import androidx.lifecycle.ViewModelProvider;

import com.falahfinance.falahfinance.MainActivity;
import com.falahfinance.falahfinance.R;
import com.falahfinance.falahfinance.utils.validators.EmailValidator;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class LoginActivity extends ComponentActivity {

    private AuthViewModel vm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        vm = new ViewModelProvider(this).get(AuthViewModel.class);

        TextInputLayout tilEmail = findViewById(R.id.tilEmail);
        TextInputLayout tilPassword = findViewById(R.id.tilPassword);
        TextInputEditText etEmail = findViewById(R.id.etEmail);
        TextInputEditText etPassword = findViewById(R.id.etPassword);
        MaterialButton btnLogin = findViewById(R.id.btnLogin);
        TextView tvGoRegister = findViewById(R.id.tvGoRegister);

        vm.getAuthResult().observe(this, result -> {
            if (result.success) {
                startActivity(new Intent(this, MainActivity.class));
                finish();
            } else {
                Toast.makeText(this, result.message, Toast.LENGTH_LONG).show();
            }
        });

        btnLogin.setOnClickListener(v -> {
            // Clear previous errors
            tilEmail.setError(null);
            tilPassword.setError(null);

            String email = etEmail.getText() == null ? "" : etEmail.getText().toString().trim();
            String pass = etPassword.getText() == null ? "" : etPassword.getText().toString();

            boolean ok = true;

            if (!EmailValidator.isValid(email)) {
                tilEmail.setError("Enter a valid email.");
                ok = false;
            }
            if (pass.isEmpty()) {
                tilPassword.setError("Password is required.");
                ok = false;
            }

            if (!ok) return;

            vm.login(email, pass);
        });

        tvGoRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class))
        );
    }
}
