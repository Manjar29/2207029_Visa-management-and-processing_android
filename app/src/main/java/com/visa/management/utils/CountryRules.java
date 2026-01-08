package com.visa.management.utils;

import java.util.HashMap;
import java.util.Map;

/**
 * Country-specific visa rules and restrictions
 */
public class CountryRules {
    
    // Country constants
    public static final String INDIA = "India";
    public static final String BANGLADESH = "Bangladesh";
    public static final String JAPAN = "Japan";
    public static final String MALAYSIA = "Malaysia";
    public static final String NEW_ZEALAND = "New Zealand";
    public static final String SINGAPORE = "Singapore";
    
    // Visa type constants
    public static final String VISA_TOURIST = "Tourist";
    public static final String VISA_MEDICAL = "Medical";
    public static final String VISA_STUDENT = "Student";
    public static final String VISA_WORK = "Work";
    
    /**
     * Check if a country allows a specific visa type
     * @param country Destination country
     * @param visaType Type of visa
     * @return true if allowed, false otherwise
     */
    public static boolean isVisaTypeAllowed(String country, String visaType) {
        switch (country) {
            case BANGLADESH:
                // Bangladesh does not provide Work Visa
                return !visaType.equals(VISA_WORK);
                
            case SINGAPORE:
                // Singapore does not provide Tourist or Work Visa
                return !visaType.equals(VISA_TOURIST) && !visaType.equals(VISA_WORK);
                
            default:
                // All other countries allow all visa types
                return true;
        }
    }
    
    /**
     * Validate application based on country-specific rules
     * @param country Destination country
     * @param travelHistory Travel history text
     * @return ValidationResult object with result and message
     */
    public static ValidationResult validateCountryRules(String country, String travelHistory) {
        switch (country) {
            case INDIA:
                // India: Cannot apply if traveled to Pakistan
                if (travelHistory != null && 
                    travelHistory.toLowerCase().contains("pakistan")) {
                    return new ValidationResult(false, 
                        "India does not accept applications from people who have traveled to Pakistan.");
                }
                break;
                
            case NEW_ZEALAND:
                // New Zealand: Must have traveled to at least 2 different countries
                if (travelHistory == null || 
                    travelHistory.toLowerCase().contains("no travel") ||
                    travelHistory.toLowerCase().contains("single country")) {
                    return new ValidationResult(false, 
                        "New Zealand requires applicants to have traveled to at least 2 different countries.");
                }
                break;
        }
        
        return new ValidationResult(true, "Validation passed");
    }
    
    /**
     * Get country-specific requirements message
     * @param country Destination country
     * @return Requirements message
     */
    public static String getCountryRequirements(String country) {
        switch (country) {
            case INDIA:
                return "Note: Applicants who have traveled to Pakistan cannot apply for Indian visa.";
            case BANGLADESH:
                return "Note: Bangladesh does not provide Work Visa.";
            case JAPAN:
                return "Note: Financial verification (bank balance) is required.";
            case NEW_ZEALAND:
                return "Note: Must have traveled to at least 2 different countries.";
            case SINGAPORE:
                return "Note: Singapore does not provide Tourist or Work Visa.";
            default:
                return "";
        }
    }
    
    /**
     * Validation result class
     */
    public static class ValidationResult {
        private final boolean valid;
        private final String message;
        
        public ValidationResult(boolean valid, String message) {
            this.valid = valid;
            this.message = message;
        }
        
        public boolean isValid() {
            return valid;
        }
        
        public String getMessage() {
            return message;
        }
    }
}
