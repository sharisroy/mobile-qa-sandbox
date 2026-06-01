package com.haris.testapp;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Patterns;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class RegistrationActivity extends AppCompatActivity {

    private TextInputLayout   tilName, tilEmail, tilPassword, tilConfirmPassword;
    private TextInputEditText etName,  etEmail,  etPassword,  etConfirmPassword;
    private View loadingOverlay;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registration);

        initViews();
        setupToolbar();
        setupRealTimeValidation();

        MaterialButton btnSubmit = findViewById(R.id.btn_submit);
        MaterialButton btnBack   = findViewById(R.id.btn_back_to_home);

        btnSubmit.setOnClickListener(v -> {
            if (validateForm()) submitRegistration();
        });
        btnBack.setOnClickListener(v -> finish());
    }

    // ── View init ─────────────────────────────────────────────────────────

    private void initViews() {
        tilName            = findViewById(R.id.til_full_name);
        tilEmail           = findViewById(R.id.til_email);
        tilPassword        = findViewById(R.id.til_password);
        tilConfirmPassword = findViewById(R.id.til_confirm_password);

        etName            = findViewById(R.id.et_full_name);
        etEmail           = findViewById(R.id.et_email);
        etPassword        = findViewById(R.id.et_password);
        etConfirmPassword = findViewById(R.id.et_confirm_password);

        loadingOverlay = findViewById(R.id.loading_overlay);
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setHomeAsUpIndicator(R.drawable.ic_back);
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // ── Real-time validation ───────────────────────────────────────────────

    private void setupRealTimeValidation() {
        addClearErrorWatcher(etName, tilName);
        addClearErrorWatcher(etEmail, tilEmail);
        addClearErrorWatcher(etPassword, tilPassword);

        etConfirmPassword.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {}
            @Override
            public void afterTextChanged(Editable s) {
                String pass    = getText(etPassword);
                String confirm = s.toString();
                if (!confirm.isEmpty() && !pass.isEmpty() && !pass.equals(confirm)) {
                    tilConfirmPassword.setError(getString(R.string.error_passwords_mismatch));
                } else {
                    tilConfirmPassword.setError(null);
                }
            }
        });
    }

    private void addClearErrorWatcher(TextInputEditText et, TextInputLayout til) {
        et.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {}
            @Override
            public void afterTextChanged(Editable s) {
                if (s.length() > 0) til.setError(null);
            }
        });
    }

    // ── Validation ────────────────────────────────────────────────────────

    private boolean validateForm() {
        boolean valid = true;

        // Name
        if (getText(etName).isEmpty()) {
            tilName.setError(getString(R.string.error_full_name_required));
            valid = false;
        }

        // Email
        String email = getText(etEmail);
        if (email.isEmpty()) {
            tilEmail.setError(getString(R.string.error_email_required));
            valid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError(getString(R.string.error_email_invalid));
            valid = false;
        } else if (ProfileDataStore.hasRegistered()
                && ProfileDataStore.getInstance().email.equalsIgnoreCase(email)) {
            tilEmail.setError(getString(R.string.error_email_already_registered));
            valid = false;
        }

        // Password
        String password = getText(etPassword);
        if (password.isEmpty()) {
            tilPassword.setError(getString(R.string.error_password_required));
            valid = false;
        } else if (password.length() < 8) {
            tilPassword.setError(getString(R.string.error_password_length));
            valid = false;
        }

        // Confirm password
        String confirm = getText(etConfirmPassword);
        if (confirm.isEmpty()) {
            tilConfirmPassword.setError(getString(R.string.error_confirm_password_required));
            valid = false;
        } else if (!confirm.equals(password)) {
            tilConfirmPassword.setError(getString(R.string.error_passwords_mismatch));
            valid = false;
        }

        return valid;
    }

    // ── Submit ────────────────────────────────────────────────────────────

    private void submitRegistration() {
        loadingOverlay.setVisibility(View.VISIBLE);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            ProfileDataStore d = ProfileDataStore.getInstance();
            d.fullName = getText(etName);
            d.email    = getText(etEmail);
            d.password = getText(etPassword);

            loadingOverlay.setVisibility(View.GONE);
            Toast.makeText(this, R.string.toast_register_success, Toast.LENGTH_LONG).show();
            finish(); // return to HomeActivity (login screen)
        }, 1200);
    }

    // ── Helpers ───────────────────────────────────────────────────────────

    private String getText(TextInputEditText et) {
        Editable e = et.getText();
        return e == null ? "" : e.toString().trim();
    }
}
