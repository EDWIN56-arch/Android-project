package com.example.foodwastereductionapp;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private static final String PREF_NAME = "UserSession";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_LAST_ACTIVE = "lastActive";
    private static final long TIMEOUT_DURATION = 30 * 60 * 1000; // 30 minutes in milliseconds

    private final SharedPreferences sharedPreferences;
    private final SharedPreferences.Editor editor;

    public SessionManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
    }

    public void login() {
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putLong(KEY_LAST_ACTIVE, System.currentTimeMillis());
        editor.apply();
    }

    public void logout() {
        editor.putBoolean(KEY_IS_LOGGED_IN, false);
        editor.apply();
    }

    public boolean isLoggedIn() {
        return sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public boolean isSessionExpired() {
        long lastActive = sharedPreferences.getLong(KEY_LAST_ACTIVE, 0);
        return System.currentTimeMillis() - lastActive > TIMEOUT_DURATION;
    }

    public void updateLastActive() {
        editor.putLong(KEY_LAST_ACTIVE, System.currentTimeMillis());
        editor.apply();
    }
}
