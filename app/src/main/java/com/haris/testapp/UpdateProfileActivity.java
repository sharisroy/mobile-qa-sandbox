package com.haris.testapp;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.CheckBox;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Calendar;

public class UpdateProfileActivity extends AppCompatActivity {

    private TextInputLayout   tilFullName, tilEmail, tilGender, tilDob, tilAddress, tilMobile;
    private TextInputEditText etFullName, etEmail, etDob, etAddress, etMobile;
    private AutoCompleteTextView acvGender;
    private RadioGroup rgMaritalStatus;
    private TextView   tvMaritalError, tvTermsError;
    private CheckBox   cbTerms;
    private View       loadingOverlay;

    private String selectedMaritalStatus = "";

    private static final String[] GENDERS = {
            "Male", "Female", "Non-Binary", "Prefer not to say"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update_profile);

        initViews();
        setupToolbar();
        setupDropdowns();
        setupDobPicker();
        setupMaritalStatusListener();
        setupRealTimeValidation();
        populateExistingData();

        MaterialButton btnSave   = findViewById(R.id.btn_save_profile);
        MaterialButton btnCancel = findViewById(R.id.btn_cancel);

        btnSave.setOnClickListener(v -> {
            if (validateForm()) saveProfile();
        });
        btnCancel.setOnClickListener(v -> finish());
    }

    // ── View init ─────────────────────────────────────────────────────────

    private void initViews() {
        tilFullName = findViewById(R.id.til_full_name);
        tilEmail    = findViewById(R.id.til_email);
        tilGender   = findViewById(R.id.til_gender);
        tilDob      = findViewById(R.id.til_dob);
        tilAddress  = findViewById(R.id.til_address);
        tilMobile   = findViewById(R.id.til_mobile);

        etFullName = findViewById(R.id.et_full_name);
        etEmail    = findViewById(R.id.et_email);
        etDob      = findViewById(R.id.et_dob);
        etAddress  = findViewById(R.id.et_address);
        etMobile   = findViewById(R.id.et_mobile);

        acvGender = findViewById(R.id.acv_gender);

        rgMaritalStatus = findViewById(R.id.rg_marital_status);
        tvMaritalError  = findViewById(R.id.tv_marital_error);
        tvTermsError    = findViewById(R.id.tv_terms_error);
        cbTerms         = findViewById(R.id.cb_terms);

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

    // ── Dropdowns ─────────────────────────────────────────────────────────

    private void setupDropdowns() {
        ArrayAdapter<String> genderAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_dropdown_item_1line, GENDERS);
        acvGender.setAdapter(genderAdapter);
        acvGender.setOnItemClickListener((p, v, pos, id) -> tilGender.setError(null));
    }

    // ── Date picker ───────────────────────────────────────────────────────

    private void setupDobPicker() {
        etDob.setOnClickListener(v -> showDatePicker());
        tilDob.setEndIconOnClickListener(v -> showDatePicker());
    }

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        // Default to 18 years ago
        cal.add(Calendar.YEAR, -18);
        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, day) -> {
                    String date = String.format("%02d/%02d/%04d", day, month + 1, year);
                    etDob.setText(date);
                    tilDob.setError(null);
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        );
        dialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        dialog.show();
    }

    // ── Marital status ────────────────────────────────────────────────────

    private void setupMaritalStatusListener() {
        rgMaritalStatus.setOnCheckedChangeListener((group, checkedId) -> {
            tvMaritalError.setVisibility(View.GONE);
            if      (checkedId == R.id.rb_single)   selectedMaritalStatus = getString(R.string.marital_single);
            else if (checkedId == R.id.rb_married)  selectedMaritalStatus = getString(R.string.marital_married);
            else if (checkedId == R.id.rb_divorced) selectedMaritalStatus = getString(R.string.marital_divorced);
            else if (checkedId == R.id.rb_widowed)  selectedMaritalStatus = getString(R.string.marital_widowed);
        });
    }

    // ── Real-time validation ───────────────────────────────────────────────

    private void setupRealTimeValidation() {
        addClearErrorWatcher(etFullName, tilFullName);
        addClearErrorWatcher(etEmail,    tilEmail);
        addClearErrorWatcher(etAddress,  tilAddress);
        addClearErrorWatcher(etMobile,   tilMobile);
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

    // ── Pre-fill existing data ─────────────────────────────────────────────

    private void populateExistingData() {
        ProfileDataStore d = ProfileDataStore.getInstance();
        etFullName.setText(d.fullName);
        etEmail.setText(d.email);
        if (!d.gender.isEmpty())       acvGender.setText(d.gender, false);
        if (!d.dob.isEmpty())          etDob.setText(d.dob);
        if (!d.address.isEmpty())      etAddress.setText(d.address);
        if (!d.mobileNumber.isEmpty()) etMobile.setText(d.mobileNumber);

        String ms = d.maritalStatus;
        if (!ms.isEmpty()) {
            if      (getString(R.string.marital_single).equals(ms))   rgMaritalStatus.check(R.id.rb_single);
            else if (getString(R.string.marital_married).equals(ms))  rgMaritalStatus.check(R.id.rb_married);
            else if (getString(R.string.marital_divorced).equals(ms)) rgMaritalStatus.check(R.id.rb_divorced);
            else if (getString(R.string.marital_widowed).equals(ms))  rgMaritalStatus.check(R.id.rb_widowed);
            selectedMaritalStatus = ms;
        }
    }

    // ── Form validation ───────────────────────────────────────────────────

    private boolean validateForm() {
        boolean valid = true;

        // Full Name
        if (getText(etFullName).isEmpty()) {
            tilFullName.setError(getString(R.string.error_full_name_required));
            valid = false;
        }

        // Email
        String email = getText(etEmail);
        if (email.isEmpty()) {
            tilEmail.setError(getString(R.string.error_email_required));
            valid = false;
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError(getString(R.string.error_email_invalid));
            valid = false;
        }

        // Gender
        if (acvGender.getText().toString().trim().isEmpty()) {
            tilGender.setError(getString(R.string.error_gender_required));
            valid = false;
        }

        // Date of Birth
        if (getText(etDob).isEmpty()) {
            tilDob.setError(getString(R.string.error_dob_required));
            valid = false;
        }

        // Marital Status
        if (selectedMaritalStatus.isEmpty()) {
            tvMaritalError.setText(getString(R.string.error_marital_required));
            tvMaritalError.setVisibility(View.VISIBLE);
            valid = false;
        }

        // Address
        if (getText(etAddress).isEmpty()) {
            tilAddress.setError(getString(R.string.error_address_required));
            valid = false;
        }

        // Mobile Number
        String mobile = getText(etMobile);
        if (mobile.isEmpty()) {
            tilMobile.setError(getString(R.string.error_mobile_required));
            valid = false;
        } else if (mobile.replaceAll("[^0-9]", "").length() < 7) {
            tilMobile.setError(getString(R.string.error_mobile_invalid));
            valid = false;
        }

        // Terms & Conditions
        if (!cbTerms.isChecked()) {
            tvTermsError.setText(getString(R.string.error_terms_required));
            tvTermsError.setVisibility(View.VISIBLE);
            valid = false;
        } else {
            tvTermsError.setVisibility(View.GONE);
        }

        return valid;
    }

    // ── Save ──────────────────────────────────────────────────────────────

    private void saveProfile() {
        loadingOverlay.setVisibility(View.VISIBLE);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            ProfileDataStore d = ProfileDataStore.getInstance();
            d.fullName      = getText(etFullName);
            d.email         = getText(etEmail);
            d.gender        = acvGender.getText().toString().trim();
            d.dob           = getText(etDob);
            d.maritalStatus = selectedMaritalStatus;
            d.address       = getText(etAddress);
            d.mobileNumber  = getText(etMobile);

            loadingOverlay.setVisibility(View.GONE);
            Toast.makeText(this, R.string.toast_profile_updated, Toast.LENGTH_SHORT).show();

            // Return to profile screen
            Intent intent = new Intent(this, ProfileActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        }, 1200);
    }

    // ── Helpers ───────────────────────────────────────────────────────────

    private String getText(TextInputEditText et) {
        Editable e = et.getText();
        return e == null ? "" : e.toString().trim();
    }
}
