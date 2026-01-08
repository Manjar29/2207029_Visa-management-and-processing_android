package com.visa.management.utils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Random;

/**
 * Utility class for generating application IDs and passwords
 */
public class ApplicationIdGenerator {
    
    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int PASSWORD_LENGTH = 8;
    
    /**
     * Generate a unique application ID
     * Format: VSA-YYYY-NNNNN (e.g., VSA-2026-12345)
     * @return Generated application ID
     */
    public static String generateApplicationId() {
        SimpleDateFormat yearFormat = new SimpleDateFormat("yyyy", Locale.US);
        String year = yearFormat.format(new Date());
        
        // Generate random 5-digit number
        Random random = new Random();
        int randomNumber = 10000 + random.nextInt(90000); // 10000 to 99999
        
        return "VSA-" + year + "-" + randomNumber;
    }
    
    /**
     * Generate a random password
     * @return 8-character random alphanumeric password
     */
    public static String generatePassword() {
        Random random = new Random();
        StringBuilder password = new StringBuilder(PASSWORD_LENGTH);
        
        for (int i = 0; i < PASSWORD_LENGTH; i++) {
            int index = random.nextInt(CHARACTERS.length());
            password.append(CHARACTERS.charAt(index));
        }
        
        return password.toString();
    }
}
