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
    private static final int DATABASE_VERSION = 2;
    
    // Table names
    private static final String TABLE_ADMINS = "admins";
    private static final String TABLE_APPLICANTS = "applicants";
    private static final String TABLE_VISA_DETAILS = "visa_details";
    private static final String TABLE_MESSAGES = "messages";
    private static final String TABLE_NOTICES = "notices";
    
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
    private static final String COL_APP_REJECTION_REASON = "rejection_reason";
    private static final String COL_APP_REJECTED_BY = "rejected_by";
    private static final String COL_APP_CREATED_AT = "created_at";
    
    // Visa details table columns
    private static final String COL_DETAIL_ID = "id";
    private static final String COL_DETAIL_APPLICATION_ID = "application_id";
    private static final String COL_DETAIL_FIELD_NAME = "field_name";
    private static final String COL_DETAIL_FIELD_VALUE = "field_value";
    
    // Messages table columns
    private static final String COL_MSG_ID = "id";
    private static final String COL_MSG_APPLICATION_ID = "application_id";
    private static final String COL_MSG_SENDER_TYPE = "sender_type";
    private static final String COL_MSG_SENDER_NAME = "sender_name";
    private static final String COL_MSG_MESSAGE = "message";
    private static final String COL_MSG_IS_READ = "is_read";
    private static final String COL_MSG_CREATED_AT = "created_at";
    
    // Notices table columns
    private static final String COL_NOTICE_ID = "id";
    private static final String COL_NOTICE_TITLE = "title";
    private static final String COL_NOTICE_CONTENT = "content";
    private static final String COL_NOTICE_COUNTRY = "country";
    private static final String COL_NOTICE_POSTED_BY = "posted_by";
    private static final String COL_NOTICE_CREATED_AT = "created_at";
    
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
                COL_APP_REJECTION_REASON + " TEXT, " +
                COL_APP_REJECTED_BY + " TEXT, " +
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
        
        // Create messages table
        String createMessagesTable = "CREATE TABLE " + TABLE_MESSAGES + " (" +
                COL_MSG_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_MSG_APPLICATION_ID + " TEXT NOT NULL, " +
                COL_MSG_SENDER_TYPE + " TEXT NOT NULL, " +
                COL_MSG_SENDER_NAME + " TEXT NOT NULL, " +
                COL_MSG_MESSAGE + " TEXT NOT NULL, " +
                COL_MSG_IS_READ + " INTEGER DEFAULT 0, " +
                COL_MSG_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY(" + COL_MSG_APPLICATION_ID + ") REFERENCES " +
                TABLE_APPLICANTS + "(" + COL_APP_APPLICATION_ID + "))";
        db.execSQL(createMessagesTable);
        
        // Create notices table
        String createNoticesTable = "CREATE TABLE " + TABLE_NOTICES + " (" +
                COL_NOTICE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_NOTICE_TITLE + " TEXT NOT NULL, " +
                COL_NOTICE_CONTENT + " TEXT NOT NULL, " +
                COL_NOTICE_COUNTRY + " TEXT, " +
                COL_NOTICE_POSTED_BY + " TEXT NOT NULL, " +
                COL_NOTICE_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP)";
        db.execSQL(createNoticesTable);
        
        // Initialize default admin accounts
        initializeAdmins(db);
    }
    
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            // Add new columns to applicants table
            db.execSQL("ALTER TABLE " + TABLE_APPLICANTS + " ADD COLUMN " + COL_APP_REJECTION_REASON + " TEXT");
            db.execSQL("ALTER TABLE " + TABLE_APPLICANTS + " ADD COLUMN " + COL_APP_REJECTED_BY + " TEXT");
            
            // Create new tables
            String createMessagesTable = "CREATE TABLE IF NOT EXISTS " + TABLE_MESSAGES + " (" +
                    COL_MSG_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_MSG_APPLICATION_ID + " TEXT NOT NULL, " +
                    COL_MSG_SENDER_TYPE + " TEXT NOT NULL, " +
                    COL_MSG_SENDER_NAME + " TEXT NOT NULL, " +
                    COL_MSG_MESSAGE + " TEXT NOT NULL, " +
                    COL_MSG_IS_READ + " INTEGER DEFAULT 0, " +
                    COL_MSG_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP)";
            db.execSQL(createMessagesTable);
            
            String createNoticesTable = "CREATE TABLE IF NOT EXISTS " + TABLE_NOTICES + " (" +
                    COL_NOTICE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_NOTICE_TITLE + " TEXT NOT NULL, " +
                    COL_NOTICE_CONTENT + " TEXT NOT NULL, " +
                    COL_NOTICE_COUNTRY + " TEXT, " +
                    COL_NOTICE_POSTED_BY + " TEXT NOT NULL, " +
                    COL_NOTICE_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP)";
            db.execSQL(createNoticesTable);
        }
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
        
        long result = -1;
        try {
            db.beginTransaction();
            result = db.insert(TABLE_APPLICANTS, null, values);
            if (result != -1) {
                db.setTransactionSuccessful();
            }
        } finally {
            db.endTransaction();
        }
        
        return result;
    }
    
    /**
     * Insert visa details
     */
    public void insertVisaDetails(String applicationId, Map<String, String> details) {
        SQLiteDatabase db = this.getWritableDatabase();
        
        try {
            db.beginTransaction();
            for (Map.Entry<String, String> entry : details.entrySet()) {
                ContentValues values = new ContentValues();
                values.put(COL_DETAIL_APPLICATION_ID, applicationId);
                values.put(COL_DETAIL_FIELD_NAME, entry.getKey());
                values.put(COL_DETAIL_FIELD_VALUE, entry.getValue());
                db.insert(TABLE_VISA_DETAILS, null, values);
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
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
        
        int rowsAffected = 0;
        try {
            db.beginTransaction();
            rowsAffected = db.update(TABLE_APPLICANTS,
                    values,
                    COL_APP_APPLICATION_ID + " = ?",
                    new String[]{applicationId});
            if (rowsAffected > 0) {
                db.setTransactionSuccessful();
            }
        } finally {
            db.endTransaction();
        }
        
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
        
        int rowsAffected = 0;
        try {
            db.beginTransaction();
            rowsAffected = db.update(TABLE_APPLICANTS,
                    values,
                    COL_APP_APPLICATION_ID + " = ?",
                    new String[]{applicationId});
            if (rowsAffected > 0) {
                db.setTransactionSuccessful();
            }
        } finally {
            db.endTransaction();
        }
        
        return rowsAffected > 0;
    }
    
    /**
     * Update application status to Rejected
     */
    public boolean rejectApplication(String applicationId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(COL_APP_STATUS, "Rejected");
        
        int rowsAffected = 0;
        try {
            db.beginTransaction();
            rowsAffected = db.update(TABLE_APPLICANTS,
                    values,
                    COL_APP_APPLICATION_ID + " = ?",
                    new String[]{applicationId});
            if (rowsAffected > 0) {
                db.setTransactionSuccessful();
            }
        } finally {
            db.endTransaction();
        }
        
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
        
        int rejectionReasonIndex = cursor.getColumnIndex(COL_APP_REJECTION_REASON);
        if (rejectionReasonIndex != -1 && !cursor.isNull(rejectionReasonIndex)) {
            applicant.setRejectionReason(cursor.getString(rejectionReasonIndex));
        }
        
        int rejectedByIndex = cursor.getColumnIndex(COL_APP_REJECTED_BY);
        if (rejectedByIndex != -1 && !cursor.isNull(rejectedByIndex)) {
            applicant.setRejectedBy(cursor.getString(rejectedByIndex));
        }
        
        return applicant;
    }
    
    // ==================== MESSAGE METHODS ====================
    
    /**
     * Send a message
     */
    public long sendMessage(String applicationId, String senderType, String senderName, String message) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(COL_MSG_APPLICATION_ID, applicationId);
        values.put(COL_MSG_SENDER_TYPE, senderType);
        values.put(COL_MSG_SENDER_NAME, senderName);
        values.put(COL_MSG_MESSAGE, message);
        values.put(COL_MSG_IS_READ, 0);
        
        long result = -1;
        try {
            db.beginTransaction();
            result = db.insert(TABLE_MESSAGES, null, values);
            if (result != -1) {
                db.setTransactionSuccessful();
            }
        } finally {
            db.endTransaction();
        }
        
        return result;
    }
    
    /**
     * Get messages for an application
     */
    public List<Map<String, String>> getMessages(String applicationId) {
        List<Map<String, String>> messages = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        Cursor cursor = db.query(TABLE_MESSAGES,
                null,
                COL_MSG_APPLICATION_ID + " = ?",
                new String[]{applicationId},
                null, null,
                COL_MSG_CREATED_AT + " ASC");
        
        if (cursor != null && cursor.moveToFirst()) {
            do {
                Map<String, String> message = new HashMap<>();
                message.put("id", String.valueOf(cursor.getInt(cursor.getColumnIndexOrThrow(COL_MSG_ID))));
                message.put("sender_type", cursor.getString(cursor.getColumnIndexOrThrow(COL_MSG_SENDER_TYPE)));
                message.put("sender_name", cursor.getString(cursor.getColumnIndexOrThrow(COL_MSG_SENDER_NAME)));
                message.put("message", cursor.getString(cursor.getColumnIndexOrThrow(COL_MSG_MESSAGE)));
                message.put("is_read", String.valueOf(cursor.getInt(cursor.getColumnIndexOrThrow(COL_MSG_IS_READ))));
                message.put("created_at", cursor.getString(cursor.getColumnIndexOrThrow(COL_MSG_CREATED_AT)));
                messages.add(message);
            } while (cursor.moveToNext());
            cursor.close();
        }
        
        return messages;
    }
    
    /**
     * Mark message as read
     */
    public void markMessageAsRead(int messageId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_MSG_IS_READ, 1);
        
        try {
            db.beginTransaction();
            db.update(TABLE_MESSAGES,
                    values,
                    COL_MSG_ID + " = ?",
                    new String[]{String.valueOf(messageId)});
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }
    
    /**
     * Mark all messages from a sender type as read for an application
     */
    public void markMessagesAsRead(String applicationId, String senderType) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_MSG_IS_READ, 1);
        
        try {
            db.beginTransaction();
            db.update(TABLE_MESSAGES,
                    values,
                    COL_MSG_APPLICATION_ID + " = ? AND " + COL_MSG_SENDER_TYPE + " = ?",
                    new String[]{applicationId, senderType});
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }
    
    /**
     * Get unread message count for application
     */
    public int getUnreadMessageCount(String applicationId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_MESSAGES + " WHERE " + 
                COL_MSG_APPLICATION_ID + " = ? AND " + COL_MSG_IS_READ + " = 0",
                new String[]{applicationId});
        
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }
    
    // ==================== NOTICE METHODS ====================
    
    /**
     * Post a notice
     */
    public long postNotice(String title, String content, String country, String postedBy) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(COL_NOTICE_TITLE, title);
        values.put(COL_NOTICE_CONTENT, content);
        values.put(COL_NOTICE_COUNTRY, country);
        values.put(COL_NOTICE_POSTED_BY, postedBy);
        
        long result = -1;
        try {
            db.beginTransaction();
            result = db.insert(TABLE_NOTICES, null, values);
            if (result != -1) {
                db.setTransactionSuccessful();
            }
        } finally {
            db.endTransaction();
        }
        
        return result;
    }
    
    /**
     * Get all notices (global and country-specific)
     */
    public List<Map<String, String>> getNotices(String country) {
        List<Map<String, String>> notices = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_NOTICES + " WHERE " +
                COL_NOTICE_COUNTRY + " IS NULL OR " + COL_NOTICE_COUNTRY + " = ? " +
                "ORDER BY " + COL_NOTICE_CREATED_AT + " DESC",
                new String[]{country});
        
        if (cursor != null && cursor.moveToFirst()) {
            do {
                Map<String, String> notice = new HashMap<>();
                notice.put("id", String.valueOf(cursor.getInt(cursor.getColumnIndexOrThrow(COL_NOTICE_ID))));
                notice.put("title", cursor.getString(cursor.getColumnIndexOrThrow(COL_NOTICE_TITLE)));
                notice.put("content", cursor.getString(cursor.getColumnIndexOrThrow(COL_NOTICE_CONTENT)));
                
                int countryIndex = cursor.getColumnIndex(COL_NOTICE_COUNTRY);
                if (countryIndex != -1 && !cursor.isNull(countryIndex)) {
                    notice.put("country", cursor.getString(countryIndex));
                } else {
                    notice.put("country", "All Countries");
                }
                
                notice.put("posted_by", cursor.getString(cursor.getColumnIndexOrThrow(COL_NOTICE_POSTED_BY)));
                notice.put("created_at", cursor.getString(cursor.getColumnIndexOrThrow(COL_NOTICE_CREATED_AT)));
                notices.add(notice);
            } while (cursor.moveToNext());
            cursor.close();
        }
        
        return notices;
    }
    
    /**
     * Delete a notice
     */
    public boolean deleteNotice(int noticeId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsAffected = db.delete(TABLE_NOTICES,
                COL_NOTICE_ID + " = ?",
                new String[]{String.valueOf(noticeId)});
        return rowsAffected > 0;
    }
    
    // ==================== REJECTION WITH REASON ====================
    
    /**
     * Reject application with reason
     */
    public boolean rejectApplicationWithReason(String applicationId, String reason, String rejectedBy) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(COL_APP_STATUS, "Rejected");
        values.put(COL_APP_REJECTION_REASON, reason);
        values.put(COL_APP_REJECTED_BY, rejectedBy);
        
        int rowsAffected = db.update(TABLE_APPLICANTS,
                values,
                COL_APP_APPLICATION_ID + " = ?",
                new String[]{applicationId});
        
        return rowsAffected > 0;
    }
}
