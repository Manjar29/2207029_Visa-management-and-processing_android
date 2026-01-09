package com.visa.management.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Session manager for handling user sessions
 */
public class SessionManager {
    private static final String PREF_NAME = "VisaManagementSession";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_USER_TYPE = "userType";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_APPLICATION_ID = "applicationId";
    private static final String KEY_COUNTRY = "country";
    private static final String KEY_NAME = "name";
    
    public static final String USER_TYPE_ADMIN = "admin";
    public static final String USER_TYPE_APPLICANT = "applicant";
    
    private SharedPreferences preferences;
    private SharedPreferences.Editor editor;
    private Context context;
    
    private static SessionManager instance;
    
    private SessionManager(Context context) {
        this.context = context.getApplicationContext();
        preferences = this.context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = preferences.edit();
    }
    
    public static synchronized SessionManager getInstance(Context context) {
        if (instance == null) {
            instance = new SessionManager(context);
        }
        return instance;
    }
    
    /**
     * Create admin login session
     */
    public void createAdminSession(String username, String country) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putString(KEY_USER_TYPE, USER_TYPE_ADMIN);
        editor.putString(KEY_USERNAME, username);
        editor.putString(KEY_COUNTRY, country);
        editor.apply();
    }
    
    /**
     * Create applicant login session
     */
    public void createApplicantSession(String applicationId, String name) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putString(KEY_USER_TYPE, USER_TYPE_APPLICANT);
        editor.putString(KEY_APPLICATION_ID, applicationId);
        editor.putString(KEY_NAME, name);
        editor.apply();
    }
    
    /**
     * Check if user is logged in
     */
    public boolean isLoggedIn() {
        return preferences.getBoolean(KEY_IS_LOGGED_IN, false);
    }
    
    /**
     * Get user type (admin or applicant)
     */
    public String getUserType() {
        return preferences.getString(KEY_USER_TYPE, null);
    }
    
    /**
     * Get admin username
     */
    public String getUsername() {
        return preferences.getString(KEY_USERNAME, null);
    }
    
    /**
     * Get applicant application ID
     */
    public String getApplicationId() {
        return preferences.getString(KEY_APPLICATION_ID, null);
    }
    
    /**
     * Get admin country
     */
    public String getCountry() {
        return preferences.getString(KEY_COUNTRY, null);
    }
    
    /**
     * Get user name
     */
    public String getName() {
        return preferences.getString(KEY_NAME, null);
    }
    
    /**
     * Get applicant name
     */
    public String getApplicantName() {
        return preferences.getString(KEY_NAME, null);
    }
    
    /**
     * Check if user is admin
     */
    public boolean isAdmin() {
        return USER_TYPE_ADMIN.equals(getUserType());
    }
    
    /**
     * Check if admin is logged in
     */
    public boolean isAdminLoggedIn() {
        return isLoggedIn() && USER_TYPE_ADMIN.equals(getUserType());
    }
    
    /**
     * Check if user is applicant
     */
    public boolean isApplicant() {
        return USER_TYPE_APPLICANT.equals(getUserType());
    }
    
    /**
     * Check if applicant is logged in
     */
    public boolean isApplicantLoggedIn() {
        return isLoggedIn() && USER_TYPE_APPLICANT.equals(getUserType());
    }
    
    /**
     * Logout user and clear session
     */
    public void logout() {
        editor.clear();
        editor.apply();
    }
    
    /**
     * Clear session (alias for logout)
     */
    public void clearSession() {
        logout();
    }
}
