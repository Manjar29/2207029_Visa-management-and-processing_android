package com.visa.management.activities;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.visa.management.R;
import com.visa.management.database.FirebaseHelper;
import com.visa.management.models.Applicant;
import com.visa.management.models.Notice;
import com.visa.management.utils.CountryRules;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

public class ApplyVisaActivity extends AppCompatActivity {
    
    private FirebaseHelper firebaseHelper;
    
    // Personal Information
    private TextInputEditText edtFirstName, edtLastName, edtNationalId;
    private AutoCompleteTextView spinnerNationality;
    private TextInputEditText edtPassport, edtEmail, edtPhone, edtAddress, edtPassword, edtConfirmPassword;
    private TextInputEditText edtTravelHistory;
    
    // Document Upload
    private MaterialButton btnUploadPassport, btnUploadPhoto, btnUploadOther;
    private TextView txtPassportFile, txtPhotoFile, txtOtherFile;
    private Uri passportUri, photoUri, otherUri;
    private String passportBase64, photoBase64, otherBase64;
    private String passportFileName, photoFileName, otherFileName;
    private ActivityResultLauncher<String> pickPassport, pickPhoto, pickOther;
    
    // Visa Information
    private AutoCompleteTextView spinnerCountry, spinnerVisaType;
    private MaterialButton btnSubmit, btnBack;
    private String preSelectedCountry; // Country from SelectCountryActivity
    private String preSelectedVisaType; // Visa type from SelectVisaTypeActivity
    
    // Notices
    private MaterialCardView cardImportantNotice;
    private TextView txtNoticeTitle, txtNoticeContent, txtNoticeDate, txtNoticeEmpty;
    private MaterialButton btnViewAllNotices;

    // Additional Fields Container
    private View layoutTouristFields, layoutMedicalFields, layoutStudentFields, layoutWorkFields;
    
    // Tourist Visa Fields
    private TextInputEditText edtPlacesToVisit, edtHotelPnr, edtFlightNumber, edtJourneyDate;
    private TextInputEditText edtBankAccount, edtBankAccountNumber, edtFamilyRef, edtLocalRef;
    
    // Medical Visa Fields
    private TextInputEditText edtMedicalDiagnosis, edtHospitalName, edtDoctorName, edtAppointmentDate;
    
    // Student Visa Fields
    private TextInputEditText edtUniversityName, edtProgramName, edtProgramDuration, edtProgramStartDate, edtEducation;
    
    // Work Visa Fields
    private TextInputEditText edtCompanyName, edtCompanyAddress, edtJobPosition, edtContractDuration, edtStartDate, edtSalary;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_apply_visa);
        
        firebaseHelper = FirebaseHelper.getInstance();
        
        // Setup file pickers
        setupFilePickers();
        
        // Get pre-selected country and visa type from intent
        preSelectedCountry = getIntent().getStringExtra("country");
        preSelectedVisaType = getIntent().getStringExtra("visaType");
        
        initializeViews();
        setupSpinners();
        setupListeners();
        
        // Set pre-selected values if available
        if (preSelectedCountry != null) {
            spinnerCountry.setText(preSelectedCountry, false);
            spinnerCountry.setEnabled(false);
            loadCountryNotice(preSelectedCountry);
        }
        if (preSelectedVisaType != null) {
            spinnerVisaType.setText(preSelectedVisaType, false);
            spinnerVisaType.setEnabled(false);
            showVisaSpecificFields(preSelectedVisaType);
        }
    }
    
    private void setupFilePickers() {
        pickPassport = registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
            if (uri != null) {
                passportUri = uri;
                passportFileName = getFileName(uri);
                passportBase64 = convertUriToBase64(uri);
                if (passportBase64 != null) {
                    txtPassportFile.setText("File selected: " + passportFileName);
                    Toast.makeText(this, "Passport document ready", Toast.LENGTH_SHORT).show();
                } else {
                    txtPassportFile.setText("Failed to load file");
                    Toast.makeText(this, "Failed to read passport document", Toast.LENGTH_SHORT).show();
                }
            }
        });
        
        pickPhoto = registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
            if (uri != null) {
                photoUri = uri;
                photoFileName = getFileName(uri);
                photoBase64 = convertUriToBase64(uri);
                if (photoBase64 != null) {
                    txtPhotoFile.setText("File selected: " + photoFileName);
                    Toast.makeText(this, "Photo ready", Toast.LENGTH_SHORT).show();
                } else {
                    txtPhotoFile.setText("Failed to load file");
                    Toast.makeText(this, "Failed to read photo", Toast.LENGTH_SHORT).show();
                }
            }
        });
        
        pickOther = registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
            if (uri != null) {
                otherUri = uri;
                otherFileName = getFileName(uri);
                otherBase64 = convertUriToBase64(uri);
                if (otherBase64 != null) {
                    txtOtherFile.setText("File selected: " + otherFileName);
                    Toast.makeText(this, "Document ready", Toast.LENGTH_SHORT).show();
                } else {
                    txtOtherFile.setText("Failed to load file");
                    Toast.makeText(this, "Failed to read document", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
    
    private void initializeViews() {
        try {
            // Personal Information
            edtFirstName = findViewById(R.id.edtFirstName);
            edtLastName = findViewById(R.id.edtLastName);
            edtNationalId = findViewById(R.id.edtNationalId);
            spinnerNationality = findViewById(R.id.spinnerNationality);
            edtPassport = findViewById(R.id.edtPassport);
            edtEmail = findViewById(R.id.edtEmail);
            edtPhone = findViewById(R.id.edtPhone);
            edtAddress = findViewById(R.id.edtAddress);
            edtPassword = findViewById(R.id.edtPassword);
            edtConfirmPassword = findViewById(R.id.edtConfirmPassword);
            edtTravelHistory = findViewById(R.id.edtTravelHistory);
            
            // Document Upload
            btnUploadPassport = findViewById(R.id.btnUploadPassport);
            btnUploadPhoto = findViewById(R.id.btnUploadPhoto);
            btnUploadOther = findViewById(R.id.btnUploadOther);
            txtPassportFile = findViewById(R.id.txtPassportFile);
            txtPhotoFile = findViewById(R.id.txtPhotoFile);
            txtOtherFile = findViewById(R.id.txtOtherFile);
            
            // Visa Information
            spinnerCountry = findViewById(R.id.spinnerCountry);
            spinnerVisaType = findViewById(R.id.spinnerVisaType);
            
            // Buttons
            btnSubmit = findViewById(R.id.btnSubmit);
            btnBack = findViewById(R.id.btnBack);

            // Notices
            cardImportantNotice = findViewById(R.id.cardImportantNotice);
            txtNoticeTitle = findViewById(R.id.txtNoticeTitle);
            txtNoticeContent = findViewById(R.id.txtNoticeContent);
            txtNoticeDate = findViewById(R.id.txtNoticeDate);
            txtNoticeEmpty = findViewById(R.id.txtNoticeEmpty);
            btnViewAllNotices = findViewById(R.id.btnViewAllNotices);
            
            // Additional Fields Layouts
            layoutTouristFields = findViewById(R.id.layoutTouristFields);
            layoutMedicalFields = findViewById(R.id.layoutMedicalFields);
            layoutStudentFields = findViewById(R.id.layoutStudentFields);
            layoutWorkFields = findViewById(R.id.layoutWorkFields);
            
            // Tourist Fields
            edtPlacesToVisit = findViewById(R.id.edtPlacesToVisit);
            edtHotelPnr = findViewById(R.id.edtHotelPnr);
            edtFlightNumber = findViewById(R.id.edtFlightNumber);
            edtJourneyDate = findViewById(R.id.edtJourneyDate);
            edtBankAccount = findViewById(R.id.edtBankAccount);
            edtBankAccountNumber = findViewById(R.id.edtBankAccountNumber);
            edtFamilyRef = findViewById(R.id.edtFamilyRef);
            edtLocalRef = findViewById(R.id.edtLocalRef);
            
            // Medical Fields
            edtMedicalDiagnosis = findViewById(R.id.edtMedicalDiagnosis);
            edtHospitalName = findViewById(R.id.edtHospitalName);
            edtDoctorName = findViewById(R.id.edtDoctorName);
            edtAppointmentDate = findViewById(R.id.edtAppointmentDate);
            
            // Student Fields
            edtUniversityName = findViewById(R.id.edtUniversityName);
            edtProgramName = findViewById(R.id.edtProgramName);
            edtProgramDuration = findViewById(R.id.edtProgramDuration);
            edtProgramStartDate = findViewById(R.id.edtProgramStartDate);
            edtEducation = findViewById(R.id.edtEducation);
            
            // Work Fields
            edtCompanyName = findViewById(R.id.edtCompanyName);
            edtCompanyAddress = findViewById(R.id.edtCompanyAddress);
            edtJobPosition = findViewById(R.id.edtJobPosition);
            edtContractDuration = findViewById(R.id.edtContractDuration);
            edtStartDate = findViewById(R.id.edtStartDate);
            edtSalary = findViewById(R.id.edtSalary);
        } catch (Exception e) {
            Toast.makeText(this, "Error initializing form: " + e.getMessage(), Toast.LENGTH_LONG).show();
            Log.e("ApplyVisaActivity", "Error in initializeViews", e);
        }
    }
    
    private void setupSpinners() {
        // Nationality Spinner - 50 countries
        String[] allCountries = {
            "Afghanistan", "Australia", "Bangladesh", "Belgium", "Brazil",
            "Canada", "China", "Denmark", "Egypt", "Finland",
            "France", "Germany", "Greece", "Hong Kong", "India",
            "Indonesia", "Iran", "Iraq", "Ireland", "Israel",
            "Italy", "Japan", "Jordan", "Kenya", "Kuwait",
            "Lebanon", "Malaysia", "Maldives", "Mexico", "Nepal",
            "Netherlands", "New Zealand", "Nigeria", "Norway", "Oman",
            "Pakistan", "Philippines", "Poland", "Portugal", "Qatar",
            "Russia", "Saudi Arabia", "Singapore", "South Africa", "South Korea",
            "Spain", "Sri Lanka", "Sweden", "Switzerland", "Thailand",
            "Turkey", "UAE", "United Kingdom", "United States", "Vietnam"
        };
        
        // Setup Nationality dropdown - 50 countries
        ArrayAdapter<String> nationalityAdapter = new ArrayAdapter<>(this, 
            android.R.layout.simple_dropdown_item_1line, allCountries);
        spinnerNationality.setAdapter(nationalityAdapter);
        spinnerNationality.setDropDownHeight(800);
        
        // Destination Country - Only 6 working countries
        String[] destinationCountries = {
            "Bangladesh", "India", "Japan", "Malaysia", "New Zealand", "Singapore"
        };
        ArrayAdapter<String> countryAdapter = new ArrayAdapter<>(this, 
            android.R.layout.simple_dropdown_item_1line, destinationCountries);
        spinnerCountry.setAdapter(countryAdapter);
        
        // Visa Type Spinner
        String[] visaTypes = {"Tourist Visa", "Medical Visa", "Student Visa", "Work Visa"};
        ArrayAdapter<String> visaAdapter = new ArrayAdapter<>(this,
            android.R.layout.simple_dropdown_item_1line, visaTypes);
        spinnerVisaType.setAdapter(visaAdapter);
    }
    
    private void setupListeners() {
        // Document Upload Listeners
        btnUploadPassport.setOnClickListener(v -> pickPassport.launch("*/*"));
        btnUploadPhoto.setOnClickListener(v -> pickPhoto.launch("image/*"));
        btnUploadOther.setOnClickListener(v -> pickOther.launch("*/*"));
        
        // Country selection listener for notices
        spinnerCountry.setOnItemClickListener((parent, view, position, id) -> {
            String country = spinnerCountry.getText().toString();
            loadCountryNotice(country);
        });

        // Visa Type Selection Listener
        spinnerVisaType.setOnItemClickListener((parent, view, position, id) -> {
            String visaType = spinnerVisaType.getText().toString();
            showVisaSpecificFields(visaType);
        });
        
        // Journey Date Picker for Tourist Visa
        if (edtJourneyDate != null) {
            edtJourneyDate.setFocusable(false);
            edtJourneyDate.setClickable(true);
            edtJourneyDate.setOnClickListener(v -> showDatePicker());
        }
        
        btnSubmit.setOnClickListener(v -> submitApplication());
        btnBack.setOnClickListener(v -> finish());

        btnViewAllNotices.setOnClickListener(v -> openNoticesScreen());
    }
    
    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);
        
        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
            (view, selectedYear, selectedMonth, selectedDay) -> {
                // Validate that selected date is in the future
                Calendar selectedDate = Calendar.getInstance();
                selectedDate.set(selectedYear, selectedMonth, selectedDay);
                
                Calendar today = Calendar.getInstance();
                today.set(Calendar.HOUR_OF_DAY, 0);
                today.set(Calendar.MINUTE, 0);
                today.set(Calendar.SECOND, 0);
                today.set(Calendar.MILLISECOND, 0);
                
                if (selectedDate.before(today)) {
                    Toast.makeText(this, "Journey date must be in the future", Toast.LENGTH_SHORT).show();
                } else {
                    String date = String.format(Locale.US, "%02d/%02d/%d", selectedDay, selectedMonth + 1, selectedYear);
                    edtJourneyDate.setText(date);
                }
            }, year, month, day);
        
        // Set minimum date to tomorrow
        calendar.add(Calendar.DAY_OF_MONTH, 1);
        datePickerDialog.getDatePicker().setMinDate(calendar.getTimeInMillis());
        datePickerDialog.show();
    }

    private void openNoticesScreen() {
        String country = spinnerCountry.getText().toString().trim();
        if (country.isEmpty()) {
            Toast.makeText(this, "Select a country to view notices", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(this, NoticesActivity.class);
        intent.putExtra("country", country);
        startActivity(intent);
    }

    private void loadCountryNotice(String country) {
        if (country == null || country.trim().isEmpty()) {
            cardImportantNotice.setVisibility(View.GONE);
            btnViewAllNotices.setEnabled(false);
            return;
        }

        cardImportantNotice.setVisibility(View.VISIBLE);
        txtNoticeTitle.setVisibility(View.GONE);
        txtNoticeContent.setVisibility(View.GONE);
        txtNoticeDate.setVisibility(View.GONE);
        txtNoticeEmpty.setVisibility(View.VISIBLE);
        txtNoticeEmpty.setText(R.string.loading_notices);
        btnViewAllNotices.setEnabled(false);

        firebaseHelper.getNotices(country, new FirebaseHelper.OnNoticesListener() {
            @Override
            public void onSuccess(List<Notice> notices) {
                if (notices == null || notices.isEmpty()) {
                    txtNoticeEmpty.setVisibility(View.VISIBLE);
                    txtNoticeEmpty.setText(R.string.no_notices_for_country);
                    txtNoticeTitle.setVisibility(View.GONE);
                    txtNoticeContent.setVisibility(View.GONE);
                    txtNoticeDate.setVisibility(View.GONE);
                } else {
                    Notice latest = notices.get(0);
                    txtNoticeTitle.setVisibility(View.VISIBLE);
                    txtNoticeContent.setVisibility(View.VISIBLE);
                    txtNoticeDate.setVisibility(View.VISIBLE);
                    txtNoticeEmpty.setVisibility(View.GONE);
                    txtNoticeTitle.setText(latest.getTitle());
                    txtNoticeContent.setText(latest.getContent());
                    txtNoticeDate.setText(latest.getCreatedAt());
                }
                btnViewAllNotices.setEnabled(true);
            }

            @Override
            public void onFailure(String error) {
                txtNoticeEmpty.setVisibility(View.VISIBLE);
                txtNoticeEmpty.setText(getString(R.string.error_loading_notices));
                txtNoticeTitle.setVisibility(View.GONE);
                txtNoticeContent.setVisibility(View.GONE);
                txtNoticeDate.setVisibility(View.GONE);
                btnViewAllNotices.setEnabled(true);
            }
        });
    }
    
    private void showVisaSpecificFields(String visaType) {
        // Hide all first
        layoutTouristFields.setVisibility(View.GONE);
        layoutMedicalFields.setVisibility(View.GONE);
        layoutStudentFields.setVisibility(View.GONE);
        layoutWorkFields.setVisibility(View.GONE);
        
        // Show relevant fields
        switch (visaType) {
            case "Tourist Visa":
                layoutTouristFields.setVisibility(View.VISIBLE);
                break;
            case "Medical Visa":
                layoutMedicalFields.setVisibility(View.VISIBLE);
                break;
            case "Student Visa":
                layoutStudentFields.setVisibility(View.VISIBLE);
                break;
            case "Work Visa":
                layoutWorkFields.setVisibility(View.VISIBLE);
                break;
        }
    }
    
    private void submitApplication() {
        if (!validateInputs()) {
            return;
        }
        
        // Validate country-specific rules
        String country = spinnerCountry.getText().toString();
        String travelHistory = edtTravelHistory.getText().toString().trim();
        
        CountryRules.ValidationResult validation = CountryRules.validateCountryRules(country, travelHistory);
        if (!validation.isValid()) {
            new AlertDialog.Builder(this)
                .setTitle("Application Requirements Not Met")
                .setMessage(validation.getMessage())
                .setPositiveButton("OK", null)
                .show();
            return;
        }
        
        // Check if applicant is banned from this country
        String nationalId = edtNationalId.getText().toString().trim();
        String passport = edtPassport.getText().toString().trim();
        
        Toast.makeText(this, "Checking eligibility...", Toast.LENGTH_SHORT).show();
        
        firebaseHelper.checkIfBannedFromCountry(nationalId, passport, country, new FirebaseHelper.OnBanCheckListener() {
            @Override
            public void onCheckComplete(boolean isBanned, String banMessage) {
                if (isBanned) {
                    new AlertDialog.Builder(ApplyVisaActivity.this)
                        .setTitle("Application Not Allowed")
                        .setMessage(banMessage)
                        .setPositiveButton("OK", null)
                        .setCancelable(false)
                        .show();
                } else {
                    proceedWithApplication();
                }
            }
            
            @Override
            public void onCheckFailed(String error) {
                Toast.makeText(ApplyVisaActivity.this, "Failed to verify eligibility: " + error, Toast.LENGTH_LONG).show();
            }
        });
    }
    
    private void proceedWithApplication() {
        // Generate unique application ID
        String applicationId = generateApplicationId();
        
        // Upload documents first if any selected
        if (passportUri != null || photoUri != null || otherUri != null) {
            Toast.makeText(this, "Uploading documents...", Toast.LENGTH_SHORT).show();
            uploadDocuments(applicationId, () -> saveApplicantData(applicationId));
        } else {
            saveApplicantData(applicationId);
        }
    }
    
    private void uploadDocuments(String applicationId, Runnable onComplete) {
        // Documents are already converted to Base64 in file picker
        // No async upload needed, just proceed with save
        Log.d("ApplyVisa", "Documents ready - Passport: " + (passportBase64 != null) + 
              ", Photo: " + (photoBase64 != null) + ", Other: " + (otherBase64 != null));
        onComplete.run();
    }
    
    private void saveApplicantData(String applicationId) {
        
        // Create Applicant object
        Applicant applicant = new Applicant();
        applicant.setApplicationId(applicationId);
        applicant.setPassword(edtPassword.getText().toString().trim());
        applicant.setFirstName(edtFirstName.getText().toString().trim());
        applicant.setLastName(edtLastName.getText().toString().trim());
        applicant.setNationalId(edtNationalId.getText().toString().trim());
        applicant.setNationality(spinnerNationality.getText().toString().trim());
        applicant.setPassport(edtPassport.getText().toString().trim());
        applicant.setEmail(edtEmail.getText().toString().trim());
        applicant.setPhone(edtPhone.getText().toString().trim());
        applicant.setAddress(edtAddress.getText().toString().trim());
        applicant.setCountry(spinnerCountry.getText().toString());
        applicant.setVisaType(spinnerVisaType.getText().toString());
        applicant.setStatus("Processing");
        applicant.setTravelHistory(edtTravelHistory.getText().toString().trim());
        
        // Add document Base64 data if uploaded
        if (passportBase64 != null) {
            applicant.setPassportDocUrl(passportBase64);
            applicant.setPassportFileName(passportFileName);
        }
        if (photoBase64 != null) {
            applicant.setPhotoUrl(photoBase64);
            applicant.setPhotoFileName(photoFileName);
        }
        if (otherBase64 != null) {
            applicant.setOtherDocUrl(otherBase64);
            applicant.setOtherFileName(otherFileName);
        }
        
        // Insert applicant with callback
        firebaseHelper.insertApplicant(applicant, new FirebaseHelper.OnInsertListener() {
            @Override
            public void onSuccess(String documentId) {
                // Insert visa-specific details
                Map<String, String> details = collectVisaSpecificDetails();
                if (!details.isEmpty()) {
                    firebaseHelper.insertVisaDetails(applicationId, details, new FirebaseHelper.OnInsertListener() {
                        @Override
                        public void onSuccess(String id) {
                            showCredentialsDialog(applicationId, edtPassword.getText().toString().trim());
                        }
                        
                        @Override
                        public void onFailure(String error) {
                            showCredentialsDialog(applicationId, edtPassword.getText().toString().trim());
                        }
                    });
                } else {
                    showCredentialsDialog(applicationId, edtPassword.getText().toString().trim());
                }
            }
            
            @Override
            public void onFailure(String error) {
                Toast.makeText(ApplyVisaActivity.this, "Failed to submit application: " + error, 
                    Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private boolean validateInputs() {
        // Personal Information Validation
        if (edtFirstName.getText().toString().trim().isEmpty()) {
            edtFirstName.setError("First name is required");
            edtFirstName.requestFocus();
            return false;
        }
        
        if (edtLastName.getText().toString().trim().isEmpty()) {
            edtLastName.setError("Last name is required");
            edtLastName.requestFocus();
            return false;
        }
        
        // National ID validation: only digits, max 17 digits
        String nationalId = edtNationalId.getText().toString().trim();
        if (nationalId.isEmpty()) {
            edtNationalId.setError("National ID is required");
            edtNationalId.requestFocus();
            return false;
        }
        if (!nationalId.matches("\\d+")) {
            edtNationalId.setError("National ID must contain only digits");
            edtNationalId.requestFocus();
            return false;
        }
        if (nationalId.length() > 17) {
            edtNationalId.setError("National ID cannot exceed 17 digits");
            edtNationalId.requestFocus();
            return false;
        }
        
        if (spinnerNationality.getText().toString().trim().isEmpty()) {
            spinnerNationality.setError("Nationality is required");
            spinnerNationality.requestFocus();
            return false;
        }
        
        // Passport validation: starts with capital letter, can mix with digits, max 10 characters
        String passport = edtPassport.getText().toString().trim();
        if (passport.isEmpty()) {
            edtPassport.setError("Passport number is required");
            edtPassport.requestFocus();
            return false;
        }
        if (!passport.matches("[A-Z][A-Za-z0-9]*")) {
            edtPassport.setError("Passport must start with a capital letter");
            edtPassport.requestFocus();
            return false;
        }
        if (passport.length() > 10) {
            edtPassport.setError("Passport number cannot exceed 10 characters");
            edtPassport.requestFocus();
            return false;
        }
        
        // Email validation: must contain @
        String email = edtEmail.getText().toString().trim();
        if (email.isEmpty()) {
            edtEmail.setError("Email is required");
            edtEmail.requestFocus();
            return false;
        }
        if (!email.contains("@")) {
            edtEmail.setError("Email must contain @ sign");
            edtEmail.requestFocus();
            return false;
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            edtEmail.setError("Please enter a valid email address");
            edtEmail.requestFocus();
            return false;
        }
        
        // Phone validation: only digits, max 13 digits
        String phone = edtPhone.getText().toString().trim();
        if (phone.isEmpty()) {
            edtPhone.setError("Phone number is required");
            edtPhone.requestFocus();
            return false;
        }
        if (!phone.matches("\\d+")) {
            edtPhone.setError("Phone number must contain only digits");
            edtPhone.requestFocus();
            return false;
        }
        if (phone.length() > 13) {
            edtPhone.setError("Phone number cannot exceed 13 digits");
            edtPhone.requestFocus();
            return false;
        }
        
        if (edtAddress.getText().toString().trim().isEmpty()) {
            edtAddress.setError("Address is required");
            edtAddress.requestFocus();
            return false;
        }
        
        String password = edtPassword.getText().toString().trim();
        String confirmPassword = edtConfirmPassword.getText().toString().trim();
        
        if (password.isEmpty()) {
            edtPassword.setError("Password is required");
            edtPassword.requestFocus();
            return false;
        }
        
        if (password.length() < 6) {
            edtPassword.setError("Password must be at least 6 characters");
            edtPassword.requestFocus();
            return false;
        }
        
        if (!password.equals(confirmPassword)) {
            edtConfirmPassword.setError("Passwords do not match");
            edtConfirmPassword.requestFocus();
            return false;
        }
        
        if (spinnerCountry.getText().toString().isEmpty()) {
            spinnerCountry.setError("Please select destination country");
            spinnerCountry.requestFocus();
            return false;
        }
        
        if (spinnerVisaType.getText().toString().isEmpty()) {
            spinnerVisaType.setError("Please select visa type");
            spinnerVisaType.requestFocus();
            return false;
        }

        if (!validateFinancialFields()) {
            return false;
        }

        if (!validateVisaSpecificFields(spinnerVisaType.getText().toString())) {
            return false;
        }
        
        return true;
    }

    private boolean validateFinancialFields() {
        String bankName = edtBankAccount.getText().toString().trim();
        if (bankName.isEmpty()) {
            edtBankAccount.setError("Bank name is required");
            edtBankAccount.requestFocus();
            return false;
        }
        String bankAccountNumber = edtBankAccountNumber.getText().toString().trim();
        if (bankAccountNumber.isEmpty()) {
            edtBankAccountNumber.setError("Bank account number is required");
            edtBankAccountNumber.requestFocus();
            return false;
        }
        if (!bankAccountNumber.matches("\\d{6,18}")) {
            edtBankAccountNumber.setError("Enter a valid bank account number (6-18 digits)");
            edtBankAccountNumber.requestFocus();
            return false;
        }
        return true;
    }

    private boolean validateVisaSpecificFields(String visaType) {
        switch (visaType) {
            case "Tourist Visa":
                return ensureField(edtPlacesToVisit, "Please list your places to visit") &&
                       ensureField(edtHotelPnr, "Hotel booking / PNR is required") &&
                       ensureField(edtFlightNumber, "Flight number is required") &&
                       ensureField(edtJourneyDate, "Journey date is required");
            case "Medical Visa":
                return ensureField(edtMedicalDiagnosis, "Medical diagnosis is required") &&
                       ensureField(edtHospitalName, "Hospital name is required") &&
                       ensureField(edtDoctorName, "Doctor name is required") &&
                       ensureField(edtAppointmentDate, "Appointment date is required");
            case "Student Visa":
                return ensureField(edtUniversityName, "University name is required") &&
                       ensureField(edtProgramName, "Program name is required") &&
                       ensureField(edtProgramDuration, "Program duration is required") &&
                       ensureField(edtProgramStartDate, "Program start date is required") &&
                       ensureField(edtEducation, "Educational background is required");
            case "Work Visa":
                return ensureField(edtCompanyName, "Company name is required") &&
                       ensureField(edtCompanyAddress, "Company address is required") &&
                       ensureField(edtJobPosition, "Job position is required") &&
                       ensureField(edtContractDuration, "Contract duration is required") &&
                       ensureField(edtStartDate, "Employment start date is required") &&
                       ensureField(edtSalary, "Salary information is required");
            default:
                return true;
        }
    }

    private boolean ensureField(TextInputEditText editText, String errorMessage) {
        if (editText == null) {
            return true;
        }
        String value = editText.getText() != null ? editText.getText().toString().trim() : "";
        if (value.isEmpty()) {
            editText.setError(errorMessage);
            editText.requestFocus();
            return false;
        }
        return true;
    }
    
    private Map<String, String> collectVisaSpecificDetails() {
        Map<String, String> details = new HashMap<>();
        String visaType = spinnerVisaType.getText().toString();

        addIfNotEmpty(details, "bank_account_name", edtBankAccount);
        addIfNotEmpty(details, "bank_account_number", edtBankAccountNumber);
        
        switch (visaType) {
            case "Tourist Visa":
                addIfNotEmpty(details, "places_to_visit", edtPlacesToVisit);
                addIfNotEmpty(details, "hotel_pnr", edtHotelPnr);
                addIfNotEmpty(details, "flight_number", edtFlightNumber);
                addIfNotEmpty(details, "journey_date", edtJourneyDate);
                addIfNotEmpty(details, "family_reference", edtFamilyRef);
                addIfNotEmpty(details, "local_reference", edtLocalRef);
                break;
                
            case "Medical Visa":
                addIfNotEmpty(details, "medical_diagnosis", edtMedicalDiagnosis);
                addIfNotEmpty(details, "hospital_name", edtHospitalName);
                addIfNotEmpty(details, "doctor_name", edtDoctorName);
                addIfNotEmpty(details, "appointment_date", edtAppointmentDate);
                break;
                
            case "Student Visa":
                addIfNotEmpty(details, "university_name", edtUniversityName);
                addIfNotEmpty(details, "program_name", edtProgramName);
                addIfNotEmpty(details, "program_duration", edtProgramDuration);
                addIfNotEmpty(details, "program_start_date", edtProgramStartDate);
                addIfNotEmpty(details, "educational_background", edtEducation);
                break;
                
            case "Work Visa":
                addIfNotEmpty(details, "company_name", edtCompanyName);
                addIfNotEmpty(details, "company_address", edtCompanyAddress);
                addIfNotEmpty(details, "job_position", edtJobPosition);
                addIfNotEmpty(details, "contract_duration", edtContractDuration);
                addIfNotEmpty(details, "employment_start_date", edtStartDate);
                addIfNotEmpty(details, "salary", edtSalary);
                break;
        }
        
        return details;
    }
    
    private void addIfNotEmpty(Map<String, String> map, String key, TextInputEditText editText) {
        String value = editText.getText().toString().trim();
        if (!value.isEmpty()) {
            map.put(key, value);
        }
    }
    
    private String generateApplicationId() {
        Random random = new Random();
        int randomNum = 10000 + random.nextInt(90000); // 5 digits
        return "VSA" + randomNum;
    }
    
    private void showCredentialsDialog(String applicationId, String password) {
        String message = "Application submitted successfully!\n\n" +
                "IMPORTANT - Save these credentials:\n\n" +
                "Application ID: " + applicationId + "\n" +
                "Password: " + password + "\n\n" +
                "Use these credentials to login and track your application status.";
        
        new AlertDialog.Builder(this)
                .setTitle("Application Submitted")
                .setMessage(message)
                .setPositiveButton("OK", (dialog, which) -> finish())
                .setCancelable(false)
                .show();
    }
    
    private String convertUriToBase64(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            if (inputStream == null) {
                Log.e("ApplyVisa", "Failed to open input stream for URI: " + uri);
                return null;
            }
            
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int bytesRead;
            
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                byteArrayOutputStream.write(buffer, 0, bytesRead);
            }
            
            byte[] bytes = byteArrayOutputStream.toByteArray();
            inputStream.close();
            
            // Check file size (limit to 5MB)
            if (bytes.length > 5 * 1024 * 1024) {
                Toast.makeText(this, "File too large. Maximum 5MB allowed.", Toast.LENGTH_LONG).show();
                return null;
            }
            
            String base64 = Base64.encodeToString(bytes, Base64.NO_WRAP);
            Log.d("ApplyVisa", "Converted file to Base64, size: " + bytes.length + " bytes");
            return base64;
            
        } catch (Exception e) {
            Log.e("ApplyVisa", "Error converting URI to Base64: " + e.getMessage(), e);
            Toast.makeText(this, "Error reading file: " + e.getMessage(), Toast.LENGTH_LONG).show();
            return null;
        }
    }
    
    private String getFileName(Uri uri) {
        String fileName = "unknown";
        try {
            Cursor cursor = getContentResolver().query(uri, null, null, null, null);
            if (cursor != null) {
                int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (nameIndex >= 0 && cursor.moveToFirst()) {
                    fileName = cursor.getString(nameIndex);
                }
                cursor.close();
            }
            // Fallback to last path segment if cursor method fails
            if (fileName.equals("unknown") && uri.getLastPathSegment() != null) {
                fileName = uri.getLastPathSegment();
            }
        } catch (Exception e) {
            Log.e("ApplyVisa", "Error getting filename: " + e.getMessage(), e);
            if (uri.getLastPathSegment() != null) {
                fileName = uri.getLastPathSegment();
            }
        }
        return fileName;
    }
}
