# Android Visa Management System - Quick Start Guide

## Installation

1. **Install Android Studio** (if not already installed)
   - Download from: https://developer.android.com/studio
   - Install with default settings

2. **Open Project**
   - Launch Android Studio
   - Click "Open"
   - Navigate to: `androidVisa\2207029_Visa-management-and-processing_android`
   - Click "OK"

3. **Wait for Gradle Sync**
   - Android Studio will automatically sync
   - This may take a few minutes on first run

4. **Run the App**
   - Click the green "Run" button (▶️)
   - Select a device or create a virtual device
   - App will install and launch automatically

## Testing the App

### Test 1: Submit a Visa Application
1. Click "Apply for Visa"
2. Select "India"
3. Select "Tourist Visa"
4. Fill in all fields:
   - First Name: John
   - Last Name: Doe
   - National ID: ABC123456
   - Nationality: USA
   - Passport: P123456789
   - Email: john.doe@email.com
   - Phone: 1234567890
   - Address: 123 Main St
   - Travel History: Multiple countries
   - Previous Travels: USA, Canada, UK
5. Click "Submit Application"
6. **IMPORTANT**: Save the Application ID and Password shown!

### Test 2: Admin Login and Approval
1. Go back to home
2. Click "Login to Dashboard"
3. Select "Admin"
4. Username: `admin_india`
5. Password: `india123`
6. Click "Login"
7. You should see your test application
8. Click "Approve"
9. Enter: "30 days"
10. Click "Approve"
11. Statistics should update

### Test 3: Applicant Login
1. Logout from admin dashboard
2. Go to home
3. Click "Login to Dashboard"
4. Select "Applicant"
5. Enter the Application ID and Password from Test 1
6. Click "Login"
7. (Note: Currently redirects - full dashboard pending)

## Admin Credentials

- **India**: admin_india / india123
- **Bangladesh**: admin_bangladesh / bangladesh123
- **Japan**: admin_japan / japan123
- **Malaysia**: admin_malaysia / malaysia123
- **New Zealand**: admin_new_zealand / new_zealand123
- **Singapore**: admin_singapore / singapore123

## Troubleshooting

**Problem**: Gradle sync failed
- **Solution**: Check internet connection, restart Android Studio

**Problem**: App crashes on startup
- **Solution**: Wipe data from emulator/device settings

**Problem**: No devices available
- **Solution**: Create virtual device: Tools → Device Manager → Create Device

## Features Implemented

✅ Home screen with navigation  
✅ Country selection (6 countries)  
✅ Visa type selection (4 types)  
✅ Application form with validation  
✅ Auto-generated Application ID  
✅ Admin/Applicant login  
✅ Admin dashboard with statistics  
✅ Application list with RecyclerView  
✅ Approve/Reject functionality  
✅ Status filtering  
✅ Country-specific rules  
✅ Secure password hashing  
✅ SQLite database with auto-init  

## Next Steps

- Implement full CheckStatus feature
- Complete Applicant Dashboard
- Add document upload
- Implement PDF generation
- Add email notifications

---

For detailed documentation, see ANDROID_README.md
