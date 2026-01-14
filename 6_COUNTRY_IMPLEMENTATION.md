# 6-Country Visa System Implementation

## ✅ Implemented Features

### 1. Six Countries with Specific Rules

| Country | Visa Rules |
|---------|------------|
| 🇧🇩 **Bangladesh** | ❌ Does NOT provide Work Visa |
| 🇮🇳 **India** | ❌ Rejects applicants who traveled to Pakistan |
| 🇯🇵 **Japan** | ✅ Provides all visa types |
| 🇲🇾 **Malaysia** | ✅ Provides all visa types |
| 🇳🇿 **New Zealand** | ⚠️ Must have traveled to 2 different countries |
| 🇸🇬 **Singapore** | ❌ Does NOT provide Tourist or Work Visa |

### 2. New Application Flow

**Before:** Home → Apply → Form

**Now:** Home → **Select Country** → **View Notices** → **Select Visa Type** → Form

#### Step-by-Step:
1. **Select Country** - Choose from 6 countries
2. **Notices Section** - View important country-specific notices (auto-loads from Firestore)
3. **Visa Type Selection** - Only shows available visa types for that country
4. **Application Form** - Fill details with country-specific validation

### 3. Country-Specific Validation

#### Bangladesh
- Tourist Visa ✅
- Medical Visa ✅
- Student Visa ✅
- Work Visa ❌ (Hidden automatically)

#### India
- All visa types available ✅
- **Automatic Check:** Rejects if "Pakistan" found in travel history
- Error message shown before submission

#### New Zealand
- All visa types available ✅
- **Automatic Check:** Validates travel to 2+ countries
- Requires proper travel history input

#### Singapore
- Tourist Visa ❌ (Hidden automatically)
- Medical Visa ✅
- Student Visa ✅
- Work Visa ❌ (Hidden automatically)

### 4. Travel History Field

Added new field: **"Travel History"**
- Required for India (to check Pakistan travel)
- Required for New Zealand (to verify 2+ countries)
- Optional for other countries
- Examples:
  - "USA, UK, France" ✅
  - "Pakistan, Thailand" (rejected by India) ❌
  - "Canada" (rejected by New Zealand - only 1 country) ❌

## 🔧 Setup Required

### Add 6 Admins to Firestore

Go to [Firebase Console](https://console.firebase.google.com/project/visa-management-12f14/firestore/data) and add these admins:

1. **admin_bangladesh** - Bangladesh
2. **admin_india** - India  
3. **admin_japan** - Japan
4. **admin_malaysia** - Malaysia
5. **admin_newzealand** - New Zealand
6. **admin_singapore** - Singapore

All use password: `admin123`

See [FIRESTORE_SETUP_DATA.md](FIRESTORE_SETUP_DATA.md) for detailed instructions.

## 📱 How to Use

### As Applicant:

1. **Home Screen** → Click "Apply for Visa"
2. **Select Country** → Choose from 6 countries
3. **View Notices** → Read important notices for that country (if any)
4. **Select Visa Type** → Choose from available visa types (some may be hidden based on country)
5. **Fill Application** → Complete the form
   - Include travel history (comma-separated countries)
   - System validates country-specific rules
6. **Submit** → Get Application ID and password

### As Admin:

1. **Login** → Use country-specific admin account
   - Example: `admin_malaysia` / `admin123`
2. **Dashboard** → View applications for your country only
3. **Post Notices** → Create notices that appear in the application flow
4. **Approve/Reject** → Process applications
5. **Message** → Communicate with applicants

## 🎯 Testing Scenarios

### Test Bangladesh (No Work Visa)
1. Select Bangladesh
2. Notice: Only Tourist, Medical, Student visa cards shown
3. Work visa card is hidden

### Test India (No Pakistan travelers)
1. Select India → Any visa type
2. Fill form with travel history: "Pakistan, Thailand"
3. Submit → **Error:** "India does not accept applications from people who have traveled to Pakistan"
4. Change to: "USA, UK" → Submission allowed ✅

### Test New Zealand (Must travel 2+ countries)
1. Select New Zealand → Any visa type
2. Fill form with travel history: "Canada"
3. Submit → **Error:** "New Zealand requires applicants to have traveled to at least 2 different countries"
4. Change to: "Canada, Australia" → Submission allowed ✅

### Test Singapore (No Tourist/Work)
1. Select Singapore
2. Notice: Only Medical and Student visa cards shown
3. Tourist and Work visa cards are hidden

## 🔄 Updated Files

1. **SelectCountryActivity.java** - 6 countries selection
2. **SelectVisaTypeActivity.java** - Notices + visa type filtering
3. **ApplyVisaActivity.java** - Travel history + country validation
4. **CountryRules.java** - All country-specific rules
5. **FIRESTORE_SETUP_DATA.md** - Updated admin list
6. **activity_select_visa_type.xml** - Notices section added

## ✨ Features Added

- ✅ 6-country system
- ✅ Country-specific visa restrictions
- ✅ Notices shown before visa selection
- ✅ Travel history validation
- ✅ Automatic Pakistan detection for India
- ✅ Automatic 2-country check for New Zealand
- ✅ Hidden visa types based on country rules
- ✅ Pre-selected country and visa type in application form

Your app is now ready to handle visa applications for 6 countries with specific rules! 🚀
