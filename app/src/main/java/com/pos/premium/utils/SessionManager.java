package com.pos.premium.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.pos.premium.data.model.User;

public class SessionManager {

    private static final String PREF_NAME = "pos_session";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_DISPLAY_NAME = "display_name";
    private static final String KEY_ROLE = "role";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void createSession(User user) {
        if (user == null) {
            Log.e("SessionManager", "createSession: user is null!");
            return;
        }
        String displayName = user.getDisplayName() != null ? user.getDisplayName() : "";
        Log.d("SessionManager", "createSession: user=" + user.getUsername() + ", role=" + user.getRole());
        prefs.edit().putBoolean(KEY_IS_LOGGED_IN, true).apply();
        prefs.edit().putInt(KEY_USER_ID, user.getId()).apply();
        prefs.edit().putString(KEY_USERNAME, user.getUsername()).apply();
        prefs.edit().putString(KEY_DISPLAY_NAME, displayName).apply();
        prefs.edit().putString(KEY_ROLE, user.getRole()).apply();
    }

    public boolean isLoggedIn() {
        boolean loggedIn = prefs.getBoolean(KEY_IS_LOGGED_IN, false);
        Log.d("SessionManager", "isLoggedIn: " + loggedIn);
        return loggedIn;
    }

    public int getUserId() {
        return prefs.getInt(KEY_USER_ID, -1);
    }

    public String getUsername() {
        return prefs.getString(KEY_USERNAME, "");
    }

    public String getDisplayName() {
        return prefs.getString(KEY_DISPLAY_NAME, "");
    }

    public String getRole() {
        return prefs.getString(KEY_ROLE, "CASHIER");
    }

    public boolean isAdmin() {
        return "ADMIN".equals(getRole());
    }

    public boolean isCashier() {
        return "CASHIER".equals(getRole());
    }

    public void logout() {
        Log.d("SessionManager", "logout: clearing session");
        prefs.edit().clear().apply();
    }
}
