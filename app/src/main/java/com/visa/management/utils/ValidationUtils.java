package com.visa.management.utils;

import android.text.TextUtils;
import android.util.Patterns;

/**
 * Utility class for input validation
 */
public class ValidationUtils {
    
    /**
     * Validate email address format
     * @param email Email address to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidEmail(String email) {
        return !TextUtils.isEmpty(email) && Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }
    
    /**
     * Validate phone number (basic validation)
     * @param phone Phone number to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidPhone(String phone) {
        return !TextUtils.isEmpty(phone) && phone.length() >= 10;
    }
    
    /**
     * Check if string is empty or null
     * @param text Text to check
     * @return true if empty or null, false otherwise
     */
    public static boolean isEmpty(String text) {
        return TextUtils.isEmpty(text) || text.trim().isEmpty();
    }
    
    /**
     * Validate passport number (basic check)
     * @param passport Passport number
     * @return true if valid, false otherwise
     */
    public static boolean isValidPassport(String passport) {
        return !isEmpty(passport) && passport.length() >= 6;
    }
    
    /**
     * Validate national ID (basic check)
     * @param nationalId National ID
     * @return true if valid, false otherwise
     */
    public static boolean isValidNationalId(String nationalId) {
        return !isEmpty(nationalId) && nationalId.length() >= 5;
    }
}
