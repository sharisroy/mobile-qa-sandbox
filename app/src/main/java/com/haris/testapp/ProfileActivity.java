package com.haris.testapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

public class ProfileActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        setupToolbar();
        setupButtons();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Re-populate every time we return (e.g. after Update Profile)
        populateProfile();
    }

    // ── Toolbar (no back – profile is the post-login root) ────────────────

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar_profile);
        setSupportActionBar(toolbar);
        // Intentionally no back arrow; user must tap Logout to leave
    }

    // ── Populate all profile rows ─────────────────────────────────────────

    private void populateProfile() {
        ProfileDataStore d = ProfileDataStore.getInstance();

        // Header card
        setText(R.id.tv_profile_name,  d.fullName);
        setText(R.id.tv_profile_email, d.email);

        // Info rows (N/A shown automatically when value is empty)
        setRowData(R.id.row_full_name,      getString(R.string.profile_label_name),    d.fullName);
        setRowData(R.id.row_email,          getString(R.string.profile_label_email),   d.email);
        setRowData(R.id.row_gender,         getString(R.string.profile_label_gender),  d.gender);
        setRowData(R.id.row_dob,            getString(R.string.profile_label_dob),     d.dob);
        setRowData(R.id.row_marital_status, getString(R.string.profile_label_marital), d.maritalStatus);
        setRowData(R.id.row_address,        getString(R.string.profile_label_address), d.address);
        setRowData(R.id.row_country,        getString(R.string.profile_label_country), d.country);
        setRowData(R.id.row_mobile,         getString(R.string.profile_label_mobile),  d.mobileNumber);
    }

    private void setRowData(int rowId, String label, String value) {
        View row = findViewById(rowId);
        if (row == null) return;
        TextView tvLabel = row.findViewById(R.id.tv_row_label);
        TextView tvValue = row.findViewById(R.id.tv_row_value);
        if (tvLabel != null) tvLabel.setText(label);
        if (tvValue != null) {
            tvValue.setText(value.isEmpty() ? getString(R.string.profile_value_na) : value);
        }
    }

    private void setText(int viewId, String text) {
        TextView tv = findViewById(viewId);
        if (tv != null) tv.setText(text);
    }

    // ── Buttons ───────────────────────────────────────────────────────────

    private void setupButtons() {
        MaterialButton btnUpdate = findViewById(R.id.btn_update_profile);
        btnUpdate.setOnClickListener(v ->
                startActivity(new Intent(this, UpdateProfileActivity.class)));

        MaterialButton btnChangePassword = findViewById(R.id.btn_change_password);
        btnChangePassword.setOnClickListener(v ->
                startActivity(new Intent(this, ChangePasswordActivity.class)));

        MaterialButton btnLogout = findViewById(R.id.btn_logout);
        btnLogout.setOnClickListener(v -> {
            ProfileDataStore.getInstance().isLoggedIn = false;
            Intent intent = new Intent(this, HomeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }
}
