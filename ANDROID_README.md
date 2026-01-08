# Visa Management & Processing System - Android Application

## Overview
A comprehensive Android Visa Application & Processing System that modernizes and simplifies the workflow of visa submission, verification, and decision-making for both applicants and administrators. This is the Android port of the JavaFX desktop application.

## Features

### Core Features
- ✅ **Multi-User System**: Separate interfaces for Applicants and Administrators
- ✅ **6 Supported Countries**: India, Bangladesh, Japan, Malaysia, New Zealand, Singapore
- ✅ **4 Visa Types**: Tourist, Medical, Student, Work
- ✅ **Country-Specific Rules**: Automated validation based on destination country
- ✅ **Secure Authentication**: SHA-256 password hashing
- ✅ **SQLite Database**: Local data persistence
- ✅ **Real-Time Status Tracking**: Live application status updates
- ✅ **Admin Management**: Approve/reject applications with statistics dashboard

### Country-Specific Rules

#### India
- ❌ Applicants who have traveled to Pakistan cannot apply

#### Bangladesh
- ❌ Does not provide Work Visa

#### Japan
- ✅ Financial verification required

#### Malaysia
- ✅ Standard requirements apply

#### New Zealand
- ✅ Must have traveled to at least 2 different countries

#### Singapore
- ❌ Does not provide Tourist or Work Visa

## Technology Stack

- **Language**: Java
- **UI Framework**: Android SDK (Material Design Components)
- **Database**: SQLite (Android built-in)
- **Build System**: Gradle
- **Min SDK**: 24 (Android 7.0)
- **Target SDK**: 34 (Android 14)

## Project Structure

```
app/
├── src/
│   └── main/
│       ├── java/com/visa/management/
│       │   ├── activities/          # All Activity classes
│       │   │   ├── HomeActivity.java
│       │   │   ├── LoginActivity.java
│       │   │   ├── SelectCountryActivity.java
│       │   │   ├── SelectVisaTypeActivity.java
│       │   │   ├── ApplyVisaActivity.java
│       │   │   ├── CheckStatusActivity.java
│       │   │   ├── AdminDashboardActivity.java
│       │   │   ├── ApplicantDashboardActivity.java
│       │   │   └── ApplicationDetailsActivity.java
│       │   ├── adapters/            # RecyclerView Adapters
│       │   │   └── ApplicationAdapter.java
│       │   ├── models/              # Data models
│       │   │   ├── Admin.java
│       │   │   ├── Applicant.java
│       │   │   └── VisaApplication.java
│       │   ├── database/            # Database layer
│       │   │   └── DatabaseHelper.java
│       │   └── utils/               # Utility classes
│       │       ├── SessionManager.java
│       │       ├── PasswordHasher.java
│       │       ├── ValidationUtils.java
│       │       ├── CountryRules.java
│       │       └── ApplicationIdGenerator.java
│       ├── res/
│       │   ├── layout/              # XML layouts
│       │   │   ├── activity_home.xml
│       │   │   ├── activity_login.xml
│       │   │   ├── activity_select_country.xml
│       │   │   ├── activity_select_visa_type.xml
│       │   │   ├── activity_apply_visa.xml
│       │   │   ├── activity_admin_dashboard.xml
│       │   │   └── item_application.xml
│       │   ├── values/
│       │   │   ├── colors.xml
│       │   │   ├── strings.xml
│       │   │   └── themes.xml
│       │   └── drawable/
│       └── AndroidManifest.xml
├── build.gradle
└── proguard-rules.pro
```

## Setup Instructions

### Prerequisites
- Android Studio Arctic Fox or later
- JDK 8 or higher
- Android SDK with API Level 24+
- Gradle 7.0+

### Installation Steps

1. **Clone or Extract the Project**
   ```bash
   cd androidVisa/2207029_Visa-management-and-processing_android
   ```

2. **Open in Android Studio**
   - Launch Android Studio
   - Click "Open an Existing Project"
   - Navigate to the project directory
   - Click "OK"

3. **Sync Gradle**
   - Android Studio will automatically detect the project
   - Click "Sync Now" when prompted
   - Wait for Gradle sync to complete

4. **Build the Project**
   - Go to `Build` > `Make Project` (Ctrl+F9)
   - Ensure no errors in the build output

5. **Run the Application**
   - Connect an Android device or start an emulator
   - Click the "Run" button (Shift+F10)
   - Select your device/emulator
   - Wait for the app to install and launch

## Pre-Configured Admin Accounts

| Country        | Username              | Password          |
|----------------|-----------------------|-------------------|
| India          | admin_india           | india123          |
| Bangladesh     | admin_bangladesh      | bangladesh123     |
| Japan          | admin_japan           | japan123          |
| Malaysia       | admin_malaysia        | malaysia123       |
| New Zealand    | admin_new_zealand     | new_zealand123    |
| Singapore      | admin_singapore       | singapore123      |

## User Workflows

### Applicant Workflow
1. **Home Screen** → Click "Apply for Visa"
2. **Select Country** → Choose destination from 6 countries
3. **Select Visa Type** → Choose visa category
4. **Fill Application** → Enter personal and visa-specific details
5. **Submit** → Receive Application ID and Password
6. **Login** → Use credentials to check status anytime

### Admin Workflow
1. **Home Screen** → Click "Login to Dashboard"
2. **Login** → Select "Admin" and enter credentials
3. **Dashboard** → View statistics and applications
4. **Filter** → Filter by status (All/Processing/Approved/Rejected)
5. **Review** → View application details
6. **Decide** → Approve (with duration) or Reject
7. **Logout** → End session

## Database Schema

### Admins Table
```sql
CREATE TABLE admins (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    username TEXT UNIQUE NOT NULL,
    password TEXT NOT NULL,
    country TEXT NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);
```

### Applicants Table
```sql
CREATE TABLE applicants (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    application_id TEXT UNIQUE NOT NULL,
    password TEXT NOT NULL,
    first_name TEXT NOT NULL,
    last_name TEXT NOT NULL,
    national_id TEXT NOT NULL,
    nationality TEXT NOT NULL,
    passport TEXT NOT NULL,
    email TEXT NOT NULL,
    phone TEXT NOT NULL,
    address TEXT NOT NULL,
    country TEXT NOT NULL,
    visa_type TEXT NOT NULL,
    status TEXT DEFAULT 'Processing',
    visa_duration TEXT,
    approved_by TEXT,
    approval_date DATETIME,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);
```

### Visa Details Table
```sql
CREATE TABLE visa_details (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    application_id TEXT NOT NULL,
    field_name TEXT NOT NULL,
    field_value TEXT,
    FOREIGN KEY(application_id) REFERENCES applicants(application_id)
);
```

## Security Features

1. **Password Hashing**: SHA-256 algorithm for all passwords
2. **SQL Injection Prevention**: Prepared statements throughout
3. **Session Management**: Secure SharedPreferences storage
4. **Access Control**: Country-based admin restrictions
5. **Validation**: Input validation on all forms

## Testing

### Test Admin Login
1. Launch the app
2. Click "Login to Dashboard"
3. Select "Admin"
4. Username: `admin_india`
5. Password: `india123`
6. Should redirect to Admin Dashboard

### Test Application Submission
1. Launch the app
2. Click "Apply for Visa"
3. Select "India"
4. Select "Tourist Visa"
5. Fill all required fields
6. Submit
7. Note the Application ID and Password

### Test Application Review
1. Login as admin (for the country you applied to)
2. See your application in the list
3. Click "Approve" or "Reject"
4. For approval, enter visa duration (e.g., "30 days")
5. Verify statistics update

## Troubleshooting

### Gradle Sync Failed
- Ensure you have the correct Android SDK installed
- Check internet connection for dependency downloads
- Try `File` > `Invalidate Caches / Restart`

### App Crashes on Launch
- Check logcat for error messages
- Verify minimum SDK version is 24
- Ensure device/emulator is running Android 7.0+

### Database Errors
- Clear app data: `Settings` > `Apps` > `Visa Management System` > `Clear Data`
- Uninstall and reinstall the app
- Database will be recreated automatically

### UI Elements Not Showing
- Verify Material Design Components dependency in `build.gradle`
- Check that `themes.xml` is properly configured
- Rebuild project: `Build` > `Clean Project` then `Build` > `Rebuild Project`

## Known Limitations

1. **CheckStatusActivity**: Currently a placeholder - full implementation pending
2. **ApplicantDashboardActivity**: Basic implementation - needs enhancement
3. **ApplicationDetailsActivity**: Not fully implemented
4. **Document Upload**: File upload feature not yet implemented
5. **Visa-Specific Fields**: Dynamic form fields partially implemented

## Future Enhancements

- [ ] Complete CheckStatus feature (public access)
- [ ] Full Applicant Dashboard with detailed info
- [ ] Document upload and viewing
- [ ] Email notifications
- [ ] PDF report generation
- [ ] Biometric authentication
- [ ] Multi-language support
- [ ] Dark mode theme
- [ ] Offline mode with sync

## Dependencies

```gradle
dependencies {
    implementation 'androidx.appcompat:appcompat:1.6.1'
    implementation 'com.google.android.material:material:1.11.0'
    implementation 'androidx.constraintlayout:constraintlayout:2.1.4'
    implementation 'androidx.cardview:cardview:1.0.0'
    implementation 'androidx.recyclerview:recyclerview:1.3.2'
}
```

## Development Notes

### Adding New Countries
1. Add country name to `strings.xml`
2. Create card in `activity_select_country.xml`
3. Add click listener in `SelectCountryActivity.java`
4. Update `CountryRules.java` with country-specific rules
5. Add admin account in `DatabaseHelper.initializeAdmins()`

### Adding New Visa Types
1. Add visa type to `strings.xml`
2. Create card in `activity_select_visa_type.xml`
3. Add click listener in `SelectVisaTypeActivity.java`
4. Create visa-specific fields in `ApplyVisaActivity.java`
5. Update database insertion logic

## Contributors

- **Student ID**: 2207029
- **Project**: Visa Management and Processing System
- **Platform**: Android (Java)
- **Academic Year**: 2025-2026

## License

This is an academic project developed for educational purposes.

## Support

For issues, questions, or contributions:
- Check the troubleshooting section above
- Review the code comments in source files
- Consult Android documentation: https://developer.android.com

---

**Version**: 1.0  
**Last Updated**: January 2026  
**Platform**: Android 7.0+ (API 24+)  
**Build Tool**: Gradle 7.0+  
**IDE**: Android Studio
