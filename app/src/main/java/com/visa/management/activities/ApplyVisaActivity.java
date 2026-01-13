package com.visa.management.activities;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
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
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.visa.management.R;
import com.visa.management.database.FirebaseHelper;
import com.visa.management.models.Applicant;
import com.visa.management.utils.CountryRules;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

public class ApplyVisaActivity extends AppCompatActivity {
    
    private FirebaseHelper firebaseHelper;
    private FirebaseStorage storage;
    
    // Personal Information
    private TextInputEditText edtFirstName, edtLastName, edtNationalId;
    private AutoCompleteTextView spinnerNationality;
    private TextInputEditText edtPassport, edtEmail, edtPhone, edtAddress, edtPassword, edtConfirmPassword;
    private TextInputEditText edtTravelHistory;
    
    // Document Upload
    private MaterialButton btnUploadPassport, btnUploadPhoto, btnUploadOther;
    private TextView txtPassportFile, txtPhotoFile, txtOtherFile;
    private Uri passportUri, photoUri, otherUri;
    private String passportUrl, photoUrl, otherUrl;
    private ActivityResultLauncher<String> pickPassport, pickPhoto, pickOther;
    
    // Visa Information
    private AutoCompleteTextView spinnerCountry, spinnerVisaType;
    private MaterialButton btnSubmit, btnBack;
    private String preSelectedCountry; // Country from SelectCountryActivity
    private String preSelectedVisaType; // Visa type from SelectVisaTypeActivity
    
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
        storage = FirebaseStorage.getInstance();
        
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
                txtPassportFile.setText("File selected: " + uri.getLastPathSegment());
            }
        });
        
        pickPhoto = registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
            if (uri != null) {
                photoUri = uri;
                txtPhotoFile.setText("File selected: " + uri.getLastPathSegment());
            }
        });
        
        pickOther = registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
            if (uri != null) {
                otherUri = uri;
                txtOtherFile.setText("File selected: " + uri.getLastPathSegment());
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
        int[] uploadCount = {0};
        int totalUploads = (passportUri != null ? 1 : 0) + (photoUri != null ? 1 : 0) + (otherUri != null ? 1 : 0);
        
        if (passportUri != null) {
            StorageReference ref = storage.getReference().child("documents/" + applicationId + "/passport");
            ref.putFile(passportUri)
                .addOnSuccessListener(taskSnapshot -> ref.getDownloadUrl().addOnSuccessListener(uri -> {
                    passportUrl = uri.toString();
                    if (++uploadCount[0] == totalUploads) onComplete.run();
                }))
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Passport upload failed", Toast.LENGTH_SHORT).show();
                    if (++uploadCount[0] == totalUploads) onComplete.run();
                });
        }
        
        if (photoUri != null) {
            StorageReference ref = storage.getReference().child("documents/" + applicationId + "/photo");
            ref.putFile(photoUri)
                .addOnSuccessListener(taskSnapshot -> ref.getDownloadUrl().addOnSuccessListener(uri -> {
                    photoUrl = uri.toString();
                    if (++uploadCount[0] == totalUploads) onComplete.run();
                }))
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Photo upload failed", Toast.LENGTH_SHORT).show();
                    if (++uploadCount[0] == totalUploads) onComplete.run();
                });
        }
        
        if (otherUri != null) {
            StorageReference ref = storage.getReference().child("documents/" + applicationId + "/other");
            ref.putFile(otherUri)
                .addOnSuccessListener(taskSnapshot -> ref.getDownloadUrl().addOnSuccessListener(uri -> {
                    otherUrl = uri.toString();
                    if (++uploadCount[0] == totalUploads) onComplete.run();
                }))
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Document upload failed", Toast.LENGTH_SHORT).show();
                    if (++uploadCount[0] == totalUploads) onComplete.run();
                });
        }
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
        
        // Add document URLs if uploaded
        if (passportUrl != null) applicant.setPassportDocUrl(passportUrl);
        if (photoUrl != null) applicant.setPhotoUrl(photoUrl);
        if (otherUrl != null) applicant.setOtherDocUrl(otherUrl);
        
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
        
        return true;
    }
    
    private Map<String, String> collectVisaSpecificDetails() {
        Map<String, String> details = new HashMap<>();
        String visaType = spinnerVisaType.getText().toString();
        
        switch (visaType) {
            case "Tourist Visa":
                addIfNotEmpty(details, "places_to_visit", edtPlacesToVisit);
                addIfNotEmpty(details, "hotel_pnr", edtHotelPnr);
                addIfNotEmpty(details, "flight_number", edtFlightNumber);
                addIfNotEmpty(details, "journey_date", edtJourneyDate);
                addIfNotEmpty(details, "bank_account_name", edtBankAccount);
                addIfNotEmpty(details, "bank_account_number", edtBankAccountNumber);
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
}
