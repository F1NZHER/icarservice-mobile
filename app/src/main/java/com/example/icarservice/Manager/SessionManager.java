package com.example.icarservice.Manager;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

public class SessionManager {
    private static final String PREF_NAME = "UserSession";
    private static final String KEY_USER_ID = "userId";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_PHONE = "phone";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_ROLE = "role";
    private static final String KEY_TOKEN = "jwt_token";
    private static final String KEY_LAST_SYNC = "last_sync";
    private static final String KEY_EMAIL_VERIFIED = "emailVerified";

    private SharedPreferences sharedPreferences;
    private SharedPreferences.Editor editor;
    private Context context;

    public SessionManager(Context context) {
        this.context = context;
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
    }

    public void createLoginSession(int userId, String username, String email, String phone,
                                   String role, String token, boolean isEmailVerified) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putInt(KEY_USER_ID, userId);
        editor.putString(KEY_USERNAME, username);
        editor.putString(KEY_EMAIL, email);
        editor.putString(KEY_PHONE, phone);
        editor.putString(KEY_ROLE, role);
        editor.putString(KEY_TOKEN, token);
        editor.putBoolean(KEY_EMAIL_VERIFIED, isEmailVerified);
        editor.putLong(KEY_LAST_SYNC, 0);
        editor.apply();

        Log.d("SessionManager", "Сессия создана: " + username + ", email: " + email);
    }

    // Для обратной совместимости
    public void createLoginSession(int userId, String username, String phone, String role, String token) {
        createLoginSession(userId, username, "", phone, role, token, false);
    }

    public void updateEmail(String email) {
        editor.putString(KEY_EMAIL, email);
        editor.apply();
    }

    public void setEmailVerified(boolean verified) {
        editor.putBoolean(KEY_EMAIL_VERIFIED, verified);
        editor.apply();
    }

    public int getUserId() {
        return sharedPreferences.getInt(KEY_USER_ID, -1);
    }

    public String getUsername() {
        return sharedPreferences.getString(KEY_USERNAME, "");
    }

    public String getEmail() {
        return sharedPreferences.getString(KEY_EMAIL, "");
    }

    public String getPhone() {
        return sharedPreferences.getString(KEY_PHONE, "");
    }

    public String getRole() {
        return sharedPreferences.getString(KEY_ROLE, "CLIENT");
    }

    public String getToken() {
        return sharedPreferences.getString(KEY_TOKEN, "");
    }

    public boolean isLoggedIn() {
        return sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public boolean isEmailVerified() {
        return sharedPreferences.getBoolean(KEY_EMAIL_VERIFIED, false);
    }

    public boolean isAdmin() {
        return "ADMIN".equals(getRole());
    }

    public boolean requiresEmailVerification() {
        return isLoggedIn() && !isEmailVerified() && !getEmail().isEmpty();
    }

    public long getLastSyncTime() {
        return sharedPreferences.getLong(KEY_LAST_SYNC, 0);
    }

    public void setLastSyncTime(long time) {
        editor.putLong(KEY_LAST_SYNC, time);
        editor.apply();
    }

    public void logout() {
        editor.clear();
        editor.apply();
        Log.d("SessionManager", "Сессия завершена");
    }

    public SharedPreferences getSharedPreferences() {
        return sharedPreferences;
    }
}