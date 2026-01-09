package com.visa.management.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.visa.management.models.Admin;
import com.visa.management.models.Applicant;
import com.visa.management.models.VisaApplication;
import com.visa.management.utils.PasswordHasher;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Database Helper class for managing SQLite database
 */
public class DatabaseHelper extends SQLiteOpenHelper {
    
    private static final String DATABASE_NAME = "visadb.db";
    private static final int DATABASE_VERSION = 1;
    
    // Table names
    private static final String TABLE_ADMINS = "admins";
    private static final String TABLE_APPLICANTS = "applicants";
    private static final String TABLE_VISA_DETAILS = "visa_details";
    
    // Admin table columns
    private static final String COL_ADMIN_ID = "id";
    private static final String COL_ADMIN_USERNAME = "username";
    private static final String COL_ADMIN_PASSWORD = "password";
    private static final String COL_ADMIN_COUNTRY = "country";
    private static final String COL_ADMIN_CREATED_AT = "created_at";
    
    // Applicant table columns
    private static final String COL_APP_ID = "id";
    private static final String COL_APP_APPLICATION_ID = "application_id";
    private static final String COL_APP_PASSWORD = "password";
    private static final String COL_APP_FIRST_NAME = "first_name";
    private static final String COL_APP_LAST_NAME = "last_name";
    private static final String COL_APP_NATIONAL_ID = "national_id";
    private static final String COL_APP_NATIONALITY = "nationality";
    private static final String COL_APP_PASSPORT = "passport";
    private static final String COL_APP_EMAIL = "email";
    private static final String COL_APP_PHONE = "phone";
    private static final String COL_APP_ADDRESS = "address";
    private static final String COL_APP_COUNTRY = "country";
    private static final String COL_APP_VISA_TYPE = "visa_type";
    private static final String COL_APP_STATUS = "status";
    private static final String COL_APP_VISA_DURATION = "visa_duration";
    private static final String COL_APP_APPROVED_BY = "approved_by";
    private static final String COL_APP_APPROVAL_DATE = "approval_date";
    private static final String COL_APP_CREATED_AT = "created_at";
    
    // Visa details table columns
    private static final String COL_DETAIL_ID = "id";
    private static final String COL_DETAIL_APPLICATION_ID = "application_id";
    private static final String COL_DETAIL_FIELD_NAME = "field_name";
    private static final String COL_DETAIL_FIELD_VALUE = "field_value";
    
    private static DatabaseHelper instance;
    
    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }
    
    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }
    
    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create admins table
        String createAdminsTable = "CREATE TABLE " + TABLE_ADMINS + " (" +
                COL_ADMIN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_ADMIN_USERNAME + " TEXT UNIQUE NOT NULL, " +
                COL_ADMIN_PASSWORD + " TEXT NOT NULL, " +
                COL_ADMIN_COUNTRY + " TEXT NOT NULL, " +
                COL_ADMIN_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP)";
        db.execSQL(createAdminsTable);
        
        // Create applicants table
        String createApplicantsTable = "CREATE TABLE " + TABLE_APPLICANTS + " (" +
                COL_APP_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_APP_APPLICATION_ID + " TEXT UNIQUE NOT NULL, " +
                COL_APP_PASSWORD + " TEXT NOT NULL, " +
                COL_APP_FIRST_NAME + " TEXT NOT NULL, " +
                COL_APP_LAST_NAME + " TEXT NOT NULL, " +
                COL_APP_NATIONAL_ID + " TEXT NOT NULL, " +
                COL_APP_NATIONALITY + " TEXT NOT NULL, " +
                COL_APP_PASSPORT + " TEXT NOT NULL, " +
                COL_APP_EMAIL + " TEXT NOT NULL, " +
                COL_APP_PHONE + " TEXT NOT NULL, " +
                COL_APP_ADDRESS + " TEXT NOT NULL, " +
                COL_APP_COUNTRY + " TEXT NOT NULL, " +
                COL_APP_VISA_TYPE + " TEXT NOT NULL, " +
                COL_APP_STATUS + " TEXT DEFAULT 'Processing', " +
                COL_APP_VISA_DURATION + " TEXT, " +
                COL_APP_APPROVED_BY + " TEXT, " +
                COL_APP_APPROVAL_DATE + " DATETIME, " +
                COL_APP_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP)";
        db.execSQL(createApplicantsTable);
        
        // Create visa details table
        String createVisaDetailsTable = "CREATE TABLE " + TABLE_VISA_DETAILS + " (" +
                COL_DETAIL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_DETAIL_APPLICATION_ID + " TEXT NOT NULL, " +
                COL_DETAIL_FIELD_NAME + " TEXT NOT NULL, " +
                COL_DETAIL_FIELD_VALUE + " TEXT, " +
                "FOREIGN KEY(" + COL_DETAIL_APPLICATION_ID + ") REFERENCES " +
                TABLE_APPLICANTS + "(" + COL_APP_APPLICATION_ID + "))";
        db.execSQL(createVisaDetailsTable);
        
        // Initialize default admin accounts
        initializeAdmins(db);
    }
    
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_VISA_DETAILS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_APPLICANTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ADMINS);
        onCreate(db);
    }
    
    /**
     * Initialize default admin accounts
     */
    private void initializeAdmins(SQLiteDatabase db) {
        String[][] admins = {
                {"admin_india", "india123", "India"},
                {"admin_bangladesh", "bangladesh123", "Bangladesh"},
                {"admin_japan", "japan123", "Japan"},
                {"admin_malaysia", "malaysia123", "Malaysia"},
                {"admin_new_zealand", "new_zealand123", "New Zealand"},
                {"admin_singapore", "singapore123", "Singapore"}
        };
        
        for (String[] admin : admins) {
            ContentValues values = new ContentValues();
            values.put(COL_ADMIN_USERNAME, admin[0]);
            values.put(COL_ADMIN_PASSWORD, PasswordHasher.hashPassword(admin[1]));
            values.put(COL_ADMIN_COUNTRY, admin[2]);
            db.insert(TABLE_ADMINS, null, values);
        }
    }
    
    /**
     * Verify admin login credentials
     */
    public Admin verifyAdminLogin(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Admin admin = null;
        
        Cursor cursor = db.query(TABLE_ADMINS,
                null,
                COL_ADMIN_USERNAME + " = ?",
                new String[]{username},
                null, null, null);
        
        if (cursor != null && cursor.moveToFirst()) {
            String storedPassword = cursor.getString(cursor.getColumnIndexOrThrow(COL_ADMIN_PASSWORD));
            if (PasswordHasher.verifyPassword(password, storedPassword)) {
                admin = new Admin();
                admin.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ADMIN_ID)));
                admin.setUsername(username);
                admin.setCountry(cursor.getString(cursor.getColumnIndexOrThrow(COL_ADMIN_COUNTRY)));
                admin.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow(COL_ADMIN_CREATED_AT)));
            }
            cursor.close();
        }
        
        return admin;
    }
    
    /**
     * Verify applicant login credentials
     */
    public Applicant verifyApplicantLogin(String applicationId, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Applicant applicant = null;
        
        Cursor cursor = db.query(TABLE_APPLICANTS,
                null,
                COL_APP_APPLICATION_ID + " = ?",
                new String[]{applicationId},
                null, null, null);
        
        if (cursor != null && cursor.moveToFirst()) {
            String storedPassword = cursor.getString(cursor.getColumnIndexOrThrow(COL_APP_PASSWORD));
            if (PasswordHasher.verifyPassword(password, storedPassword)) {
                applicant = cursorToApplicant(cursor);
            }
            cursor.close();
        }
        
        return applicant;
    }
    
    /**
     * Insert new applicant
     */
    public long insertApplicant(Applicant applicant) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(COL_APP_APPLICATION_ID, applicant.getApplicationId());
        values.put(COL_APP_PASSWORD, PasswordHasher.hashPassword(applicant.getPassword()));
        values.put(COL_APP_FIRST_NAME, applicant.getFirstName());
        values.put(COL_APP_LAST_NAME, applicant.getLastName());
        values.put(COL_APP_NATIONAL_ID, applicant.getNationalId());
        values.put(COL_APP_NATIONALITY, applicant.getNationality());
        values.put(COL_APP_PASSPORT, applicant.getPassport());
        values.put(COL_APP_EMAIL, applicant.getEmail());
        values.put(COL_APP_PHONE, applicant.getPhone());
        values.put(COL_APP_ADDRESS, applicant.getAddress());
        values.put(COL_APP_COUNTRY, applicant.getCountry());
        values.put(COL_APP_VISA_TYPE, applicant.getVisaType());
        values.put(COL_APP_STATUS, applicant.getStatus());
        
        return db.insert(TABLE_APPLICANTS, null, values);
    }
    
    /**
     * Insert visa details
     */
    public void insertVisaDetails(String applicationId, Map<String, String> details) {
        SQLiteDatabase db = this.getWritableDatabase();
        
        for (Map.Entry<String, String> entry : details.entrySet()) {
            ContentValues values = new ContentValues();
            values.put(COL_DETAIL_APPLICATION_ID, applicationId);
            values.put(COL_DETAIL_FIELD_NAME, entry.getKey());
            values.put(COL_DETAIL_FIELD_VALUE, entry.getValue());
            db.insert(TABLE_VISA_DETAILS, null, values);
        }
    }
    
    /**
     * Get applicant by application ID
     */
    public Applicant getApplicantByApplicationId(String applicationId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Applicant applicant = null;
        
        Cursor cursor = db.query(TABLE_APPLICANTS,
                null,
                COL_APP_APPLICATION_ID + " = ?",
                new String[]{applicationId},
                null, null, null);
        
        if (cursor != null && cursor.moveToFirst()) {
            applicant = cursorToApplicant(cursor);
            cursor.close();
        }
        
        return applicant;
    }
    
    /**
     * Get all applications for a specific country
     */
    public List<VisaApplication> getApplicationsByCountry(String country) {
        List<VisaApplication> applications = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        Cursor cursor = db.query(TABLE_APPLICANTS,
                null,
                COL_APP_COUNTRY + " = ?",
                new String[]{country},
                null, null,
                COL_APP_CREATED_AT + " DESC");
        
        if (cursor != null && cursor.moveToFirst()) {
            do {
                applications.add(cursorToVisaApplication(cursor));
            } while (cursor.moveToNext());
            cursor.close();
        }
        
        return applications;
    }
    
    /**
     * Get applications by country and status
     */
    public List<VisaApplication> getApplicationsByCountryAndStatus(String country, String status) {
        List<VisaApplication> applications = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        Cursor cursor = db.query(TABLE_APPLICANTS,
                null,
                COL_APP_COUNTRY + " = ? AND " + COL_APP_STATUS + " = ?",
                new String[]{country, status},
                null, null,
                COL_APP_CREATED_AT + " DESC");
        
        if (cursor != null && cursor.moveToFirst()) {
            do {
                applications.add(cursorToVisaApplication(cursor));
            } while (cursor.moveToNext());
            cursor.close();
        }
        
        return applications;
    }
    
    /**
     * Update application status (generic method)
     */
    public boolean updateApplicationStatus(String applicationId, String status, String visaDuration, String updatedBy) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
        String currentDate = dateFormat.format(new Date());
        
        values.put(COL_APP_STATUS, status);
        
        if (status.equals("Approved") && visaDuration != null) {
            values.put(COL_APP_VISA_DURATION, visaDuration);
            values.put(COL_APP_APPROVED_BY, updatedBy);
            values.put(COL_APP_APPROVAL_DATE, currentDate);
        }
        
        int rowsAffected = db.update(TABLE_APPLICANTS,
                values,
                COL_APP_APPLICATION_ID + " = ?",
                new String[]{applicationId});
        
        return rowsAffected > 0;
    }
    
    /**
     * Update application status to Approved
     */
    public boolean approveApplication(String applicationId, String visaDuration, String approvedBy) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
        String currentDate = dateFormat.format(new Date());
        
        values.put(COL_APP_STATUS, "Approved");
        values.put(COL_APP_VISA_DURATION, visaDuration);
        values.put(COL_APP_APPROVED_BY, approvedBy);
        values.put(COL_APP_APPROVAL_DATE, currentDate);
        
        int rowsAffected = db.update(TABLE_APPLICANTS,
                values,
                COL_APP_APPLICATION_ID + " = ?",
                new String[]{applicationId});
        
        return rowsAffected > 0;
    }
    
    /**
     * Update application status to Rejected
     */
    public boolean rejectApplication(String applicationId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(COL_APP_STATUS, "Rejected");
        
        int rowsAffected = db.update(TABLE_APPLICANTS,
                values,
                COL_APP_APPLICATION_ID + " = ?",
                new String[]{applicationId});
        
        return rowsAffected > 0;
    }
    
    /**
     * Get visa details for an application
     */
    public Map<String, String> getVisaDetails(String applicationId) {
        Map<String, String> details = new HashMap<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        Cursor cursor = db.query(TABLE_VISA_DETAILS,
                null,
                COL_DETAIL_APPLICATION_ID + " = ?",
                new String[]{applicationId},
                null, null, null);
        
        if (cursor != null && cursor.moveToFirst()) {
            do {
                String fieldName = cursor.getString(cursor.getColumnIndexOrThrow(COL_DETAIL_FIELD_NAME));
                String fieldValue = cursor.getString(cursor.getColumnIndexOrThrow(COL_DETAIL_FIELD_VALUE));
                details.put(fieldName, fieldValue);
            } while (cursor.moveToNext());
            cursor.close();
        }
        
        return details;
    }
    
    /**
     * Get statistics for admin dashboard
     */
    public Map<String, Integer> getStatistics(String country) {
        Map<String, Integer> stats = new HashMap<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        // Total applications
        Cursor totalCursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_APPLICANTS + " WHERE " + COL_APP_COUNTRY + " = ?",
                new String[]{country});
        if (totalCursor.moveToFirst()) {
            stats.put("total", totalCursor.getInt(0));
        }
        totalCursor.close();
        
        // Processing
        Cursor processingCursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_APPLICANTS + " WHERE " + COL_APP_COUNTRY + " = ? AND " + COL_APP_STATUS + " = 'Processing'",
                new String[]{country});
        if (processingCursor.moveToFirst()) {
            stats.put("processing", processingCursor.getInt(0));
        }
        processingCursor.close();
        
        // Approved
        Cursor approvedCursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_APPLICANTS + " WHERE " + COL_APP_COUNTRY + " = ? AND " + COL_APP_STATUS + " = 'Approved'",
                new String[]{country});
        if (approvedCursor.moveToFirst()) {
            stats.put("approved", approvedCursor.getInt(0));
        }
        approvedCursor.close();
        
        // Rejected
        Cursor rejectedCursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_APPLICANTS + " WHERE " + COL_APP_COUNTRY + " = ? AND " + COL_APP_STATUS + " = 'Rejected'",
                new String[]{country});
        if (rejectedCursor.moveToFirst()) {
            stats.put("rejected", rejectedCursor.getInt(0));
        }
        rejectedCursor.close();
        
        return stats;
    }
    
    /**
     * Convert cursor to VisaApplication object
     */
    private VisaApplication cursorToVisaApplication(Cursor cursor) {
        VisaApplication application = new VisaApplication(
            cursor.getString(cursor.getColumnIndexOrThrow(COL_APP_APPLICATION_ID))
        );
        
        // Add basic details
        String fullName = cursor.getString(cursor.getColumnIndexOrThrow(COL_APP_FIRST_NAME)) + " " + 
                         cursor.getString(cursor.getColumnIndexOrThrow(COL_APP_LAST_NAME));
        application.addDetail("full_name", fullName);
        application.addDetail("nationality", cursor.getString(cursor.getColumnIndexOrThrow(COL_APP_NATIONALITY)));
        application.addDetail("passport", cursor.getString(cursor.getColumnIndexOrThrow(COL_APP_PASSPORT)));
        application.addDetail("email", cursor.getString(cursor.getColumnIndexOrThrow(COL_APP_EMAIL)));
        application.addDetail("phone", cursor.getString(cursor.getColumnIndexOrThrow(COL_APP_PHONE)));
        application.addDetail("visa_type", cursor.getString(cursor.getColumnIndexOrThrow(COL_APP_VISA_TYPE)));
        application.addDetail("status", cursor.getString(cursor.getColumnIndexOrThrow(COL_APP_STATUS)));
        application.addDetail("created_at", cursor.getString(cursor.getColumnIndexOrThrow(COL_APP_CREATED_AT)));
        
        // Add optional details
        int visaDurationIndex = cursor.getColumnIndex(COL_APP_VISA_DURATION);
        if (visaDurationIndex != -1 && !cursor.isNull(visaDurationIndex)) {
            application.addDetail("visa_duration", cursor.getString(visaDurationIndex));
        }
        
        int approvedByIndex = cursor.getColumnIndex(COL_APP_APPROVED_BY);
        if (approvedByIndex != -1 && !cursor.isNull(approvedByIndex)) {
            application.addDetail("approved_by", cursor.getString(approvedByIndex));
        }
        
        return application;
    }
    
    /**
     * Convert cursor to Applicant object
     */
    private Applicant cursorToApplicant(Cursor cursor) {
        Applicant applicant = new Applicant();
        applicant.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_APP_ID)));
        applicant.setApplicationId(cursor.getString(cursor.getColumnIndexOrThrow(COL_APP_APPLICATION_ID)));
        applicant.setFirstName(cursor.getString(cursor.getColumnIndexOrThrow(COL_APP_FIRST_NAME)));
        applicant.setLastName(cursor.getString(cursor.getColumnIndexOrThrow(COL_APP_LAST_NAME)));
        applicant.setNationalId(cursor.getString(cursor.getColumnIndexOrThrow(COL_APP_NATIONAL_ID)));
        applicant.setNationality(cursor.getString(cursor.getColumnIndexOrThrow(COL_APP_NATIONALITY)));
        applicant.setPassport(cursor.getString(cursor.getColumnIndexOrThrow(COL_APP_PASSPORT)));
        applicant.setEmail(cursor.getString(cursor.getColumnIndexOrThrow(COL_APP_EMAIL)));
        applicant.setPhone(cursor.getString(cursor.getColumnIndexOrThrow(COL_APP_PHONE)));
        applicant.setAddress(cursor.getString(cursor.getColumnIndexOrThrow(COL_APP_ADDRESS)));
        applicant.setCountry(cursor.getString(cursor.getColumnIndexOrThrow(COL_APP_COUNTRY)));
        applicant.setVisaType(cursor.getString(cursor.getColumnIndexOrThrow(COL_APP_VISA_TYPE)));
        applicant.setStatus(cursor.getString(cursor.getColumnIndexOrThrow(COL_APP_STATUS)));
        
        int visaDurationIndex = cursor.getColumnIndex(COL_APP_VISA_DURATION);
        if (visaDurationIndex != -1 && !cursor.isNull(visaDurationIndex)) {
            applicant.setVisaDuration(cursor.getString(visaDurationIndex));
        }
        
        int approvedByIndex = cursor.getColumnIndex(COL_APP_APPROVED_BY);
        if (approvedByIndex != -1 && !cursor.isNull(approvedByIndex)) {
            applicant.setApprovedBy(cursor.getString(approvedByIndex));
        }
        
        int approvalDateIndex = cursor.getColumnIndex(COL_APP_APPROVAL_DATE);
        if (approvalDateIndex != -1 && !cursor.isNull(approvalDateIndex)) {
            applicant.setApprovalDate(cursor.getString(approvalDateIndex));
        }
        
        applicant.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow(COL_APP_CREATED_AT)));
        
        return applicant;
    }
}
