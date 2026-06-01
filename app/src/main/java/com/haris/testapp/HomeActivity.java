package com.haris.testapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Patterns;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class HomeActivity extends AppCompatActivity {

    private TextInputLayout    tilEmail, tilPassword;
    private TextInputEditText  etEmail,  etPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        tilEmail    = findViewById(R.id.til_login_email);
        tilPassword = findViewById(R.id.til_login_password);
        etEmail     = findViewById(R.id.et_login_email);
        etPassword  = findViewById(R.id.et_login_password);

        MaterialButton btnLogin    = findViewById(R.id.btn_login);
        MaterialButton btnRegister = findViewById(R.id.btn_home_register);
        MaterialButton btnFeatures = findViewById(R.id.btn_explore_features);

        btnLogin.setOnClickListener(v -> attemptLogin());
        btnRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegistrationActivity.class)));
        btnFeatures.setOnClickListener(v ->
                startActivity(new Intent(this, FeaturesActivity.class)));

        setupRealTimeValidation();
    }

    // ── Real-time error clear ──────────────────────────────────────────────

    private void setupRealTimeValidation() {
        etEmail.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {}
            @Override public void afterTextChanged(Editable s) {
                if (s.length() > 0) tilEmail.setError(null);
            }
        });
        etPassword.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {}
            @Override public void afterTextChanged(Editable s) {
                if (s.length() > 0) tilPassword.setError(null);
            }
        });
    }

    // ── Login logic ───────────────────────────────────────────────────────

    private void attemptLogin() {
        String email    = getText(etEmail);
        String password = getText(etPassword);
        boolean valid   = true;

        tilEmail.setError(null);
        tilPassword.setError(null);

        // Validate email
        if (email.isEmpty()) {
            tilEmail.setError(getString(R.string.error_email_required));
            valid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError(getString(R.string.error_email_invalid));
            valid = false;
        }

        // Validate password
        if (password.isEmpty()) {
            tilPassword.setError(getString(R.string.error_password_required));
            valid = false;
        }

        if (!valid) return;

        // Check if any user has registered
        if (!ProfileDataStore.hasRegistered()) {
            tilEmail.setError(getString(R.string.error_no_account));
            return;
        }

        ProfileDataStore d = ProfileDataStore.getInstance();

        // Check credentials
        if (!d.email.equalsIgnoreCase(email)) {
            tilEmail.setError(getString(R.string.error_invalid_credentials));
            return;
        }
        if (!d.password.equals(password)) {
            tilPassword.setError(getString(R.string.error_invalid_credentials));
            return;
        }

        // Success
        d.isLoggedIn = true;
        startActivity(new Intent(this, ProfileActivity.class));
    }

    // ── Helpers ───────────────────────────────────────────────────────────

    private String getText(TextInputEditText et) {
        Editable e = et.getText();
        return e == null ? "" : e.toString().trim();
    }
}
