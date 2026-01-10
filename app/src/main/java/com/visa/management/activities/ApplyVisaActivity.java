package com.visa.management.activities;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.visa.management.R;
import com.visa.management.database.DatabaseHelper;
import com.visa.management.models.Applicant;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

public class ApplyVisaActivity extends AppCompatActivity {
    
    private DatabaseHelper dbHelper;
    
    // Personal Information
    private TextInputEditText edtFirstName, edtLastName, edtNationalId, edtNationality;
    private TextInputEditText edtPassport, edtEmail, edtPhone, edtAddress, edtPassword, edtConfirmPassword;
    
    // Visa Information
    private AutoCompleteTextView spinnerCountry, spinnerVisaType;
    private MaterialButton btnSubmit, btnBack;
    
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
        
        dbHelper = DatabaseHelper.getInstance(this);
        initializeViews();
        setupSpinners();
        setupListeners();
    }
    
    private void initializeViews() {
        // Personal Information
        edtFirstName = findViewById(R.id.edtFirstName);
        edtLastName = findViewById(R.id.edtLastName);
        edtNationalId = findViewById(R.id.edtNationalId);
        edtNationality = findViewById(R.id.edtNationality);
        edtPassport = findViewById(R.id.edtPassport);
        edtEmail = findViewById(R.id.edtEmail);
        edtPhone = findViewById(R.id.edtPhone);
        edtAddress = findViewById(R.id.edtAddress);
        edtPassword = findViewById(R.id.edtPassword);
        edtConfirmPassword = findViewById(R.id.edtConfirmPassword);
        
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
    }
    
    private void setupSpinners() {
        // Country Spinner
        String[] countries = {"USA", "UK", "Canada", "Australia", "Germany", "France", "India", "Japan"};
        ArrayAdapter<String> countryAdapter = new ArrayAdapter<>(this, 
            android.R.layout.simple_dropdown_item_1line, countries);
        spinnerCountry.setAdapter(countryAdapter);
        
        // Visa Type Spinner
        String[] visaTypes = {"Tourist Visa", "Medical Visa", "Student Visa", "Work Visa"};
        ArrayAdapter<String> visaAdapter = new ArrayAdapter<>(this,
            android.R.layout.simple_dropdown_item_1line, visaTypes);
        spinnerVisaType.setAdapter(visaAdapter);
    }
    
    private void setupListeners() {
        // Visa Type Selection Listener
        spinnerVisaType.setOnItemClickListener((parent, view, position, id) -> {
            String visaType = spinnerVisaType.getText().toString();
            showVisaSpecificFields(visaType);
        });
        
        btnSubmit.setOnClickListener(v -> submitApplication());
        btnBack.setOnClickListener(v -> finish());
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
        
        // Generate unique application ID
        String applicationId = generateApplicationId();
        
        // Create Applicant object
        Applicant applicant = new Applicant();
        applicant.setApplicationId(applicationId);
        applicant.setPassword(edtPassword.getText().toString().trim());
        applicant.setFirstName(edtFirstName.getText().toString().trim());
        applicant.setLastName(edtLastName.getText().toString().trim());
        applicant.setNationalId(edtNationalId.getText().toString().trim());
        applicant.setNationality(edtNationality.getText().toString().trim());
        applicant.setPassport(edtPassport.getText().toString().trim());
        applicant.setEmail(edtEmail.getText().toString().trim());
        applicant.setPhone(edtPhone.getText().toString().trim());
        applicant.setAddress(edtAddress.getText().toString().trim());
        applicant.setCountry(spinnerCountry.getText().toString());
        applicant.setVisaType(spinnerVisaType.getText().toString());
        applicant.setStatus("Processing");
        
        // Insert applicant
        long result = dbHelper.insertApplicant(applicant);
        
        if (result > 0) {
            // Insert visa-specific details
            Map<String, String> details = collectVisaSpecificDetails();
            if (!details.isEmpty()) {
                dbHelper.insertVisaDetails(applicationId, details);
            }
            
            showCredentialsDialog(applicationId, edtPassword.getText().toString().trim());
        } else {
            Toast.makeText(this, "Failed to submit application. Please try again.", 
                Toast.LENGTH_SHORT).show();
        }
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
        
        if (edtNationalId.getText().toString().trim().isEmpty()) {
            edtNationalId.setError("National ID is required");
            edtNationalId.requestFocus();
            return false;
        }
        
        if (edtNationality.getText().toString().trim().isEmpty()) {
            edtNationality.setError("Nationality is required");
            edtNationality.requestFocus();
            return false;
        }
        
        if (edtPassport.getText().toString().trim().isEmpty()) {
            edtPassport.setError("Passport number is required");
            edtPassport.requestFocus();
            return false;
        }
        
        if (edtEmail.getText().toString().trim().isEmpty()) {
            edtEmail.setError("Email is required");
            edtEmail.requestFocus();
            return false;
        }
        
        if (edtPhone.getText().toString().trim().isEmpty()) {
            edtPhone.setError("Phone number is required");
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
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd", Locale.US);
        String dateStr = dateFormat.format(new Date());
        Random random = new Random();
        int randomNum = 1000 + random.nextInt(9000);
        return "APP" + dateStr + randomNum;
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
