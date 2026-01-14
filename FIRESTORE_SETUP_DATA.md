# Firestore Initial Data Setup

## CRITICAL: Add Admin Accounts

Your login fails because there are NO admin accounts in Firestore yet!

### Step 1: Go to Firebase Console

1. Open [Firebase Console](https://console.firebase.google.com/project/visa-management-12f14/firestore)
2. Click on **Firestore Database**
3. Click **Start collection**

### Step 2: Create Admins Collection

**Collection ID:** `admins`

Click **Next**, then add these documents:

#### Admin 1 - Bangladesh
- **Document ID:** `admin_bangladesh`
- **Fields:**
  - `username` (string): `admin_bangladesh`
  - `password` (string): `admin123`
  - `country` (string): `Bangladesh`
  - `createdAt` (timestamp): Click "Add timestamp"

#### Admin 2 - India
- **Document ID:** `admin_india`
- **Fields:**
  - `username` (string): `admin_india`
  - `password` (string): `admin123`
  - `country` (string): `India`
  - `createdAt` (timestamp): Click "Add timestamp"

#### Admin 3 - Japan
- **Document ID:** `admin_japan`
- **Fields:**
  - `username` (string): `admin_japan`
  - `password` (string): `admin123`
  - `country` (string): `Japan`
  - `createdAt` (timestamp): Click "Add timestamp"

#### Admin 4 - Malaysia
- **Document ID:** `admin_malaysia`
- **Fields:**
  - `username` (string): `admin_malaysia`
  - `password` (string): `admin123`
  - `country` (string): `Malaysia`
  - `createdAt` (timestamp): Click "Add timestamp"

#### Admin 5 - New Zealand
- **Document ID:** `admin_newzealand`
- **Fields:**
  - `username` (string): `admin_newzealand`
  - `password` (string): `admin123`
  - `country` (string): `New Zealand`
  - `createdAt` (timestamp): Click "Add timestamp"

#### Admin 6 - Singapore
- **Document ID:** `admin_singapore`
- **Fields:**
  - `username` (string): `admin_singapore`
  - `password` (string): `admin123`
  - `country` (string): `Singapore`
  - `createdAt` (timestamp): Click "Add timestamp"

### Step 3: Deploy Firestore Rules

1. Still in Firebase Console, go to **Firestore Database** → **Rules** tab
2. Replace with this:

```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    // Allow read access to admin collection for login
    match /admins/{adminId} {
      allow read: if true;
      allow write: if request.auth != null;
    }
    
    // Allow public read and create for applicants (for registration and status check)
    match /applicants/{applicationId} {
      allow read, create: if true;
      allow update, delete: if request.auth != null;
    }
    
    // Visa details
    match /visa_details/{docId} {
      allow read, create: if true;
      allow update, delete: if request.auth != null;
    }
    
    // Messages
    match /messages/{messageId} {
      allow read, create: if true;
      allow update, delete: if request.auth != null;
    }
    
    // Notices
    match /notices/{noticeId} {
      allow read, create: if true;
      allow update, delete: if request.auth != null;
    }
  }
}
```

3. Click **Publish**

### Step 4: Test Login

Now try logging in:
- **Username:** `admin_india`
- **Password:** `admin123`

### Step 5: Test Application

1. Go to "Apply for Visa"
2. Fill the form completely
3. Submit application
4. Save the Application ID and password shown

## If Apply Button Still Crashes

Check Android Studio Logcat for the exact error. Look for:
- Firebase initialization errors
- Missing fields
- Network connectivity issues

## Verify Internet Connection

Make sure your device/emulator has internet access to connect to Firebase!
