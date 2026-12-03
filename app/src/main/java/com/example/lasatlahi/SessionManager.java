package com.example.lasatlahi;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class SessionManager {
    private static final String PREF_NAME = "LasatLahiSession";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_USER_ID = "userId";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_FULL_NAME = "fullName";
    private static final String KEY_USER_RATING = "userRating";
    private static final String KEY_PREFERENCES_SET = "preferencesSet"; // Will be suffixed per-user
    private static final String KEY_DIETARY_EXCLUSIONS = "dietaryExclusions_user_";
    
    private SharedPreferences pref;
    private SharedPreferences.Editor editor;
    private Context context;
    
    public SessionManager(Context context) {
        this.context = context;
        pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
    }
    
    // Create login session
    public void createLoginSession(int userId, String username, String email, String fullName) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putInt(KEY_USER_ID, userId);
        editor.putString(KEY_USERNAME, username);
        editor.putString(KEY_EMAIL, email);
        editor.putString(KEY_FULL_NAME, fullName);
        editor.commit();
    }
    
    // Check if user is logged in
    public boolean isLoggedIn() {
        return pref.getBoolean(KEY_IS_LOGGED_IN, false);
    }
    
    // Get user ID
    public int getUserId() {
        return pref.getInt(KEY_USER_ID, -1);
    }
    
    // Get username
    public String getUsername() {
        return pref.getString(KEY_USERNAME, "");
    }
    
    // Get email
    public String getEmail() {
        return pref.getString(KEY_EMAIL, "");
    }
    
    // Get full name
    public String getFullName() {
        return pref.getString(KEY_FULL_NAME, "");
    }
    
    // Save user rating
    public void saveUserRating(float rating) {
        editor.putFloat(KEY_USER_RATING, rating);
        editor.commit();
    }
    
    // Get user rating
    public float getUserRating() {
        return pref.getFloat(KEY_USER_RATING, 0.0f);
    }
    
    // Set preferences as completed for a specific user
    public void setPreferencesCompletedForUser(int userId) {
        if (userId <= 0) return;
        editor.putBoolean(getPerUserPreferencesKey(userId), true);
        editor.commit();
    }

    // Check if preferences are already set for a specific user
    public boolean arePreferencesSetForUser(int userId) {
        if (userId <= 0) return false;
        return pref.getBoolean(getPerUserPreferencesKey(userId), false);
    }

    // Backward-compat: global getters used in older code paths
    public void setPreferencesCompleted() {
        int userId = getUserId();
        setPreferencesCompletedForUser(userId);
    }

    public boolean arePreferencesSet() {
        int userId = getUserId();
        return arePreferencesSetForUser(userId);
    }
    
    // Update user data
    public void updateUserData(String username, String email, String fullName) {
        editor.putString(KEY_USERNAME, username);
        editor.putString(KEY_EMAIL, email);
        editor.putString(KEY_FULL_NAME, fullName);
        editor.commit();
    }
    
    // Logout user (clear only session-related keys; keep per-user preference flags)
    public void logoutUser() {
        editor.remove(KEY_IS_LOGGED_IN);
        editor.remove(KEY_USER_ID);
        editor.remove(KEY_USERNAME);
        editor.remove(KEY_EMAIL);
        editor.remove(KEY_FULL_NAME);
        editor.remove(KEY_USER_RATING);
        editor.commit();
    }
    
    // Delete user session (for account deletion) – keeps per-user preference flags
    public void deleteUserSession() {
        logoutUser();
    }
    
    // Check if session exists and is valid
    public boolean hasValidSession() {
        return isLoggedIn() && getUserId() != -1 && !getUsername().isEmpty();
    }


    /** Save the user's selected dietary exclusions independently per account. */
    public void saveDietaryExclusionsForUser(int userId, Set<String> exclusions) {
        if (userId <= 0) return;
        Set<String> safeCopy = exclusions == null
                ? Collections.emptySet()
                : new HashSet<>(exclusions);
        editor.putStringSet(getDietaryExclusionsKey(userId), safeCopy);
        editor.apply();
    }

    /** Return a defensive copy of the saved dietary exclusions for an account. */
    public Set<String> getDietaryExclusionsForUser(int userId) {
        if (userId <= 0) return new HashSet<>();
        Set<String> saved = pref.getStringSet(getDietaryExclusionsKey(userId), Collections.emptySet());
        return saved == null ? new HashSet<>() : new HashSet<>(saved);
    }

    private String getDietaryExclusionsKey(int userId) {
        return KEY_DIETARY_EXCLUSIONS + userId;
    }

    private String getPerUserPreferencesKey(int userId) {
        return KEY_PREFERENCES_SET + "_user_" + userId;
    }
}
