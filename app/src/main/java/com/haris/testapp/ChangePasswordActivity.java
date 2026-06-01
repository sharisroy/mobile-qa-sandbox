package com.haris.testapp;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class ChangePasswordActivity extends AppCompatActivity {

    private TextInputLayout   tilCurrentPassword, tilNewPassword, tilConfirmPassword;
    private TextInputEditText etCurrentPassword,  etNewPassword,  etConfirmPassword;
    private View loadingOverlay;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password);

        initViews();
        setupToolbar();
        setupRealTimeValidation();

        MaterialButton btnUpdate = findViewById(R.id.btn_update_password);
        MaterialButton btnCancel = findViewById(R.id.btn_cancel_password);

        btnUpdate.setOnClickListener(v -> {
            if (validateForm()) updatePassword();
        });
        btnCancel.setOnClickListener(v -> finish());
    }

    // ── View init ─────────────────────────────────────────────────────────

    private void initViews() {
        tilCurrentPassword = findViewById(R.id.til_current_password);
        tilNewPassword     = findViewById(R.id.til_new_password);
        tilConfirmPassword = findViewById(R.id.til_confirm_new_password);

        etCurrentPassword = findViewById(R.id.et_current_password);
        etNewPassword     = findViewById(R.id.et_new_password);
        etConfirmPassword = findViewById(R.id.et_confirm_new_password);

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
        addClearErrorWatcher(etCurrentPassword, tilCurrentPassword);
        addClearErrorWatcher(etNewPassword,     tilNewPassword);

        // Live mismatch check on confirm field
        etConfirmPassword.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {}
            @Override
            public void afterTextChanged(Editable s) {
                String newPass  = getText(etNewPassword);
                String confirm  = s.toString();
                if (!confirm.isEmpty() && !newPass.isEmpty() && !newPass.equals(confirm)) {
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

        // Current password — must not be empty and must match stored password
        String current = getText(etCurrentPassword);
        if (current.isEmpty()) {
            tilCurrentPassword.setError(getString(R.string.error_current_password_required));
            valid = false;
        } else if (!ProfileDataStore.getInstance().password.equals(current)) {
            tilCurrentPassword.setError(getString(R.string.error_current_password_wrong));
            valid = false;
        }

        // New password
        String newPass = getText(etNewPassword);
        if (newPass.isEmpty()) {
            tilNewPassword.setError(getString(R.string.error_password_required));
            valid = false;
        } else if (newPass.length() < 8) {
            tilNewPassword.setError(getString(R.string.error_password_length));
            valid = false;
        } else if (newPass.equals(current) && !current.isEmpty()) {
            tilNewPassword.setError(getString(R.string.error_password_same_as_current));
            valid = false;
        }

        // Confirm new password
        String confirm = getText(etConfirmPassword);
        if (confirm.isEmpty()) {
            tilConfirmPassword.setError(getString(R.string.error_confirm_password_required));
            valid = false;
        } else if (!confirm.equals(newPass)) {
            tilConfirmPassword.setError(getString(R.string.error_passwords_mismatch));
            valid = false;
        }

        return valid;
    }

    // ── Update ────────────────────────────────────────────────────────────

    private void updatePassword() {
        loadingOverlay.setVisibility(View.VISIBLE);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            ProfileDataStore.getInstance().password = getText(etNewPassword);
            loadingOverlay.setVisibility(View.GONE);
            Toast.makeText(this, R.string.toast_password_updated, Toast.LENGTH_SHORT).show();
            finish(); // return to Profile
        }, 1200);
    }

    // ── Helpers ───────────────────────────────────────────────────────────

    private String getText(TextInputEditText et) {
        Editable e = et.getText();
        return e == null ? "" : e.toString().trim();
    }
}
