package com.haris.testapp;

/** Singleton in-memory store for user registration and profile data. */
public class ProfileDataStore {

    private static ProfileDataStore instance;

    // ── Registration data ──────────────────────────────────────────────────
    public String fullName = "";
    public String email    = "";
    public String password = "";

    // ── Update-profile data ────────────────────────────────────────────────
    public String gender        = "";
    public String dob           = "";
    public String maritalStatus = "";
    public String address       = "";
    public String country       = "";
    public String mobileNumber  = "";

    // ── Session state ─────────────────────────────────────────────────────
    public boolean isLoggedIn = false;

    private ProfileDataStore() {}

    public static ProfileDataStore getInstance() {
        if (instance == null) instance = new ProfileDataStore();
        return instance;
    }

    /** True once at least one user has registered. */
    public static boolean hasRegistered() {
        return instance != null && !instance.email.isEmpty();
    }

    /** True when the user has submitted the Update-Profile form at least once. */
    public boolean isProfileUpdated() {
        return !gender.isEmpty() || !dob.isEmpty() || !maritalStatus.isEmpty()
                || !address.isEmpty() || !country.isEmpty() || !mobileNumber.isEmpty();
    }
}
