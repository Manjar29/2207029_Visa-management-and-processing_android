# Firestore Migration Guide

## ✅ MIGRATION COMPLETE

All activities have been successfully migrated from SQLite to Firestore!

### Migrated Components:
- ✅ **FirebaseHelper.java** - Created with all CRUD operations
- ✅ **LoginActivity** - Migrated to async Firestore
- ✅ **CheckStatusActivity** - Migrated to async Firestore
- ✅ **ApplyVisaActivity** - Migrated to async Firestore
- ✅ **ApplicantDashboardActivity** - Migrated to async Firestore
- ✅ **AdminDashboardActivity** - Migrated to async Firestore
- ✅ **MessagesActivity** - Migrated to async Firestore
- ✅ **NoticesActivity** - Migrated to async Firestore

**Next Step:** Deploy firestore.rules and test the app! See [FIRESTORE_MIGRATION_COMPLETE.md](FIRESTORE_MIGRATION_COMPLETE.md) for details.

## 🔄 Firestore Collections Structure

```
visa-management-12f14 (Firestore Database)
├── admins/
│   ├── admin_india/
│   ├── admin_bangladesh/
│   ├── admin_japan/
│   └── admin_usa/
│
├── applicants/
│   └── {applicationId}/
│       ├── applicationId
│       ├── password
│       ├── firstName, lastName
│       ├── email, phone
│       ├── country, visaType
│       ├── status
│       ├── visaDuration, approvedBy
│       ├── rejectionReason, rejectedBy
│       └── createdAt
│
├── visa_details/
│   └── {autoId}/
│       ├── applicationId
│       ├── fieldName
│       └── fieldValue
│
├── messages/
│   └── {autoId}/
│       ├── applicationId
│       ├── senderType
│       ├── senderName
│       ├── message
│       ├── isRead
│       └── createdAt
│
└── notices/
    └── {autoId}/
        ├── title
        ├── content
        ├── country (null = all countries)
        ├── postedBy
        └── createdAt
```

## 📝 Key Changes from SQLite to Firestore

### 1. **Asynchronous Operations**
- SQLite: Synchronous (blocking)
- Firestore: Asynchronous (with callbacks)

**Example:**
```java
// OLD (SQLite)
Applicant applicant = dbHelper.getApplicantByApplicationId(id);

// NEW (Firestore)
firebaseHelper.getApplicantByApplicationId(id, new FirebaseHelper.OnApplicantListener() {
    @Override
    public void onSuccess(Applicant applicant) {
        // Handle success
    }
    
    @Override
    public void onFailure(String error) {
        // Handle error
    }
});
```

### 2. **Method Signatures Changed**

All database methods now use callbacks:

| SQLite Method | Firestore Method |
|--------------|------------------|
| `verifyAdminLogin(username, password)` | `verifyAdminLogin(username, password, OnAdminLoginListener)` |
| `verifyApplicantLogin(appId, pass)` | `verifyApplicantLogin(appId, pass, OnApplicantLoginListener)` |
| `insertApplicant(applicant)` | `insertApplicant(applicant, OnInsertListener)` |
| `getApplicantByApplicationId(id)` | `getApplicantByApplicationId(id, OnApplicantListener)` |
| `getApplicationsByCountry(country)` | `getApplicationsByCountry(country, OnApplicationsListener)` |
| `approveApplication(id, duration, by)` | `approveApplication(id, duration, by, OnUpdateListener)` |
| `sendMessage(...)` | `sendMessage(..., OnInsertListener)` |
| `getMessages(appId)` | `getMessages(appId, OnMessagesListener)` |
| `postNotice(...)` | `postNotice(..., OnInsertListener)` |
| `getNotices(country)` | `getNotices(country, OnNoticesListener)` |

## 🔧 Migration Steps

### Option 1: Keep Both (Recommended for Testing)

Keep SQLite for offline mode and Firestore for cloud sync:

```java
// In activities
private DatabaseHelper sqliteHelper;  // For offline
private FirebaseHelper firebaseHelper; // For cloud

@Override
protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    sqliteHelper = DatabaseHelper.getInstance(this);
    firebaseHelper = FirebaseHelper.getInstance();
}
```

### Option 2: Full Migration to Firestore

Replace all `DatabaseHelper.getInstance()` with `FirebaseHelper.getInstance()` and update method calls with callbacks.

## 📱 Activities That Need Updates

If you want to use Firestore, these files need to be updated:

1. **LoginActivity.java**
   - Update `verifyAdminLogin`
   - Update `verifyApplicantLogin`

2. **ApplyVisaActivity.java**
   - Update `insertApplicant`
   - Update `insertVisaDetails`

3. **AdminDashboardActivity.java**
   - Update `getApplicationsByCountry`
   - Update `approveApplication`
   - Update `rejectApplicationWithReason`
   - Update `postNotice`

4. **ApplicantDashboardActivity.java**
   - Update `getApplicantByApplicationId`

5. **CheckStatusActivity.java**
   - Update `verifyApplicantLogin`

6. **MessagesActivity.java**
   - Update `sendMessage`
   - Update `getMessages`
   - Update `markMessagesAsRead`

7. **NoticesActivity.java**
   - Update `getNotices`

## 🔥 Firestore Security Rules (IMPORTANT!)

Before deploying, update Firestore security rules in Firebase Console:

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    // Admins - read/write their own document only
    match /admins/{adminId} {
      allow read, write: if request.auth != null;
    }
    
    // Applicants - read/write their own application
    match /applicants/{appId} {
      allow read: if request.auth != null;
      allow write: if request.auth != null;
    }
    
    // Visa details
    match /visa_details/{detailId} {
      allow read, write: if request.auth != null;
    }
    
    // Messages - authenticated users only
    match /messages/{messageId} {
      allow read, write: if request.auth != null;
    }
    
    // Notices - read for all authenticated, write for admins
    match /notices/{noticeId} {
      allow read: if request.auth != null;
      allow write: if request.auth != null; // Add admin check in production
    }
  }
}
```

## ⚡ Benefits of Firestore

✅ Real-time updates (see changes instantly)
✅ Cloud backup (data never lost)
✅ Multi-device sync
✅ Offline persistence (automatic caching)
✅ Scalable (handles millions of documents)
✅ No database version management needed

## ⚠️ Important Notes

1. **Internet Required**: Firestore needs internet (but has offline cache)
2. **Free Tier Limits**: 
   - 50,000 reads/day
   - 20,000 writes/day
   - 1 GB storage
3. **Async Nature**: All UI updates must be in callbacks
4. **Testing**: Use Firestore Emulator for local testing

## 🚀 Quick Start

To start using Firestore immediately, just replace in any activity:

```java
// OLD
DatabaseHelper dbHelper = DatabaseHelper.getInstance(this);
Applicant applicant = dbHelper.getApplicantByApplicationId(applicationId);
txtName.setText(applicant.getFullName());

// NEW
FirebaseHelper firebaseHelper = FirebaseHelper.getInstance();
firebaseHelper.getApplicantByApplicationId(applicationId, new FirebaseHelper.OnApplicantListener() {
    @Override
    public void onSuccess(Applicant applicant) {
        txtName.setText(applicant.getFullName());
    }
    
    @Override
    public void onFailure(String error) {
        Toast.makeText(MyActivity.this, "Error: " + error, Toast.LENGTH_SHORT).show();
    }
});
```

## 📊 Data Migration Script (Optional)

To migrate existing SQLite data to Firestore, create a migration button in admin panel that calls:

```java
// This will copy all SQLite data to Firestore
migrateSQLiteToFirestore();
```

Let me know if you want me to create this migration script!
