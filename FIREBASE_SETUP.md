# Firebase Setup Instructions

## Step 1: Create Firebase Project

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Click "Add project" or select an existing project
3. Enter project name (e.g., "Visa Management")
4. Follow the setup wizard

## Step 2: Add Android App to Firebase

1. In Firebase Console, click the Android icon to add an Android app
2. Enter package name: `com.visa.management`
3. Enter app nickname (optional): "Visa Management Android"
4. Enter SHA-1 certificate (optional, but needed for Auth)
   - Get SHA-1: Run in terminal: `cd android && ./gradlew signingReport`
5. Click "Register app"

## Step 3: Download google-services.json

1. Download the `google-services.json` file from Firebase Console
2. **IMPORTANT**: Place it in the `app/` directory:
   ```
   2207029_Visa-management-and-processing_android/
   └── app/
       ├── build.gradle
       └── google-services.json  ← Place here
   ```
3. **DO NOT commit this file to Git** (it contains sensitive keys)

## Step 4: Enable Firebase Services

In Firebase Console, enable the services you need:

### Authentication
1. Go to "Authentication" → "Sign-in method"
2. Enable "Email/Password"
3. (Optional) Enable other providers

### Firestore Database
1. Go to "Firestore Database"
2. Click "Create database"
3. Choose "Start in test mode" (or production mode with rules)
4. Select a region close to your users

### Cloud Storage
1. Go to "Storage"
2. Click "Get started"
3. Choose security rules (test mode for development)

### Cloud Messaging (for push notifications)
1. Go to "Cloud Messaging"
2. Note your Server Key for sending notifications

## Step 5: Sync and Build

1. In Android Studio, click "Sync Now" to sync Gradle files
2. Build the project: **Build → Rebuild Project**
3. Run the app to verify Firebase is connected

## Step 6: Firestore Security Rules (Production)

Before deploying to production, update Firestore rules:

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    // Admins collection
    match /admins/{adminId} {
      allow read, write: if request.auth != null && request.auth.uid == adminId;
    }
    
    // Applicants collection
    match /applicants/{applicantId} {
      allow read, write: if request.auth != null && request.auth.uid == applicantId;
    }
    
    // Messages collection
    match /messages/{messageId} {
      allow read: if request.auth != null;
      allow write: if request.auth != null;
    }
    
    // Notices collection
    match /notices/{noticeId} {
      allow read: if request.auth != null;
      allow write: if request.auth != null; // Restrict to admins in production
    }
  }
}
```

## Firebase Services Included

The following Firebase services are now available:

- ✅ **Firebase Authentication** - User authentication
- ✅ **Cloud Firestore** - NoSQL cloud database
- ✅ **Cloud Storage** - File storage (for documents, images)
- ✅ **Cloud Messaging** - Push notifications

## Migration from SQLite to Firebase (Optional)

To migrate from SQLite to Firebase:

1. Keep SQLite as backup/offline storage
2. Use Firebase for cloud sync and real-time updates
3. Implement offline persistence with Firestore:
   ```java
   FirebaseFirestore.getInstance()
       .enablePersistence();
   ```

## Troubleshooting

### "google-services.json not found"
- Ensure file is in `app/` folder, not `app/src/`
- Sync Gradle files after adding the file

### "Default FirebaseApp is not initialized"
- Verify google-services.json is properly configured
- Check package name matches: `com.visa.management`

### Build errors after adding Firebase
- Clean project: **Build → Clean Project**
- Invalidate caches: **File → Invalidate Caches / Restart**

## Important Notes

⚠️ **Security**: 
- Never commit `google-services.json` to public repositories
- Add to `.gitignore`:
  ```
  app/google-services.json
  ```

⚠️ **Internet Required**: 
- Firebase requires internet connectivity
- Consider hybrid approach: SQLite for offline, Firebase for sync

⚠️ **Privacy**: 
- Ensure compliance with data protection regulations (GDPR, etc.)
- Visa applications contain sensitive personal information
- Use appropriate security rules and encryption
